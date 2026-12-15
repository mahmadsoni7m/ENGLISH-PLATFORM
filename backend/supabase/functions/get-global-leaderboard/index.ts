import {
  jsonResponse,
  handleOptions,
} from "../_shared/cors.ts";

import {
  createSupabaseClient,
  getAuthenticatedUser,
} from "../_shared/auth.ts";

Deno.serve(async (req: Request) => {
  const options = handleOptions(req);
  if (options) return options;

  if (req.method !== "POST") {
    return jsonResponse(
      { success: false, message: "Method not allowed" },
      405,
    );
  }

  const { user, error: authError } = await getAuthenticatedUser(req);

  if (authError || !user) {
    return jsonResponse(
      { success: false, message: authError },
      401,
    );
  }

  try {
    const body = await req.json();

    const requestedLimit = Number(body.limit ?? 100);
    const requestedOffset = Number(body.offset ?? 0);

    const limit = Number.isFinite(requestedLimit)
      ? Math.max(1, Math.min(100, Math.trunc(requestedLimit)))
      : 100;

    const offset = Number.isFinite(requestedOffset)
      ? Math.max(0, Math.trunc(requestedOffset))
      : 0;

    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const [leaderboardResult, rankResult] = await Promise.all([
      supabase.rpc("get_global_leaderboard", {
        p_limit: limit,
        p_offset: offset,
      }),
      supabase.rpc("get_my_global_rank"),
    ]);

    if (leaderboardResult.error || rankResult.error) {
      return jsonResponse(
        { success: false, message: "Could not load global leaderboard" },
        500,
      );
    }

    return jsonResponse({
      success: true,
      leaderboard: leaderboardResult.data ?? [],
      my_rank: rankResult.data ?? null,
      limit,
      offset,
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Invalid request" },
      400,
    );
  }
});
