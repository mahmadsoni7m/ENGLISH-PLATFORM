import {
  corsHeaders,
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

  if (req.method !== "GET") {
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

    const { data: profile, error } = await supabase
      .from("profiles")
      .select(
        "id, email, display_name, role, points_balance, subscription_status, trial_ends_at, subscription_ends_at"
      )
      .eq("id", user.id)
      .maybeSingle();

    if (error) {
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

    return jsonResponse({
      success: true,
      profile: {
        id: profile.id,
        email: profile.email,
        display_name: profile.display_name,
        role: profile.role,
        points_balance: profile.points_balance,
        subscription_status: profile.subscription_status,
        trial_ends_at: profile.trial_ends_at,
        subscription_ends_at: profile.subscription_ends_at,
      },
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Internal server error" },
      500,
    );
  }
});
