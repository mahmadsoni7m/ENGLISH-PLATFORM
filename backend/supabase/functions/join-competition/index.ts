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

  const { user, error: authError } =
    await getAuthenticatedUser(req);

  if (authError || !user) {
    return jsonResponse(
      { success: false, message: authError },
      401,
    );
  }

  try {
    const body = await req.json();
    const competitionId = body.competition_id;

    if (
      typeof competitionId !== "string" ||
      !competitionId.trim()
    ) {
      return jsonResponse(
        { success: false, message: "Competition ID is required" },
        400,
      );
    }

    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const { data, error } = await supabase.rpc(
      "join_competition",
      {
        p_competition_id: competitionId,
      },
    );

    if (error) {
      return jsonResponse(
        { success: false, message: "Could not join competition" },
        400,
      );
    }

    return jsonResponse({
      success: true,
      result: data,
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Invalid request" },
      400,
    );
  }
});
