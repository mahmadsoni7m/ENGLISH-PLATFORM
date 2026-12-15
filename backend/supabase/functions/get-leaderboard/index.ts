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

  if (req.method !== "GET" && req.method !== "POST") {
    return jsonResponse(
      { success: false, message: "Method not allowed" },
      405,
    );
  }

  const { user, error: authError } =
    await getAuthenticatedUser(req);

  if (authError || !user) {
    return jsonResponse(
      { success: false, message: authError },
      401,
    );
  }

  try {
    const url = new URL(req.url);
    let competitionId = url.searchParams.get("competition_id");

    if (req.method === "POST") {
      const body = await req.json();
      competitionId = body.competition_id;
    }

    if (!competitionId || typeof competitionId !== "string") {
      return jsonResponse(
        { success: false, message: "Competition ID is required" },
        400,
      );
    }

    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const { data, error } = await supabase.rpc(
      "get_competition_leaderboard",
      {
        p_competition_id: competitionId,
      },
    );

    if (error) {
      return jsonResponse(
        { success: false, message: "Could not load leaderboard" },
        400,
      );
    }

    return jsonResponse({
      success: true,
      leaderboard: data ?? [],
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Internal server error" },
      500,
    );
  }
});
