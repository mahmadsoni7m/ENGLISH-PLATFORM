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
    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const { data: profile, error: profileError } =
      await supabase
        .from("profiles")
        .select(
          "id, email, display_name, username, role, points_balance, subscription_status, trial_ends_at, subscription_ends_at",
        )
        .eq("id", user.id)
        .maybeSingle();

    if (profileError) {
      return jsonResponse(
        { success: false, message: "Could not load profile" },
        500,
      );
    }

    if (!profile) {
      return jsonResponse(
        { success: false, message: "Profile not found" },
        404,
      );
    }

    const { count, error: countError } = await supabase
      .from("exercise_completions")
      .select("id", { count: "exact", head: true })
      .eq("user_id", user.id);

    if (countError) {
      return jsonResponse(
        {
          success: false,
          message: "Could not load completed exercises",
        },
        500,
      );
    }

    return jsonResponse({
      success: true,
      profile: {
        id: profile.id,
        email: profile.email,
        display_name: profile.display_name,
        username: profile.username,
        role: profile.role,
        points_balance: profile.points_balance,
        subscription_status: profile.subscription_status,
        trial_ends_at: profile.trial_ends_at,
        subscription_ends_at: profile.subscription_ends_at,
        completed_count: count ?? 0,
      },
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Internal server error" },
      500,
    );
  }
});
