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

    const { data, error } = await supabase
      .from("competitions")
      .select(
        "id,title,description,start_date,end_date,entry_fee,prize_pool,is_active",
      )
      .eq("is_active", true)
      .order("created_at", { ascending: false });

    if (error) {
      return jsonResponse(
        { success: false, message: "Could not load competitions" },
        400,
      );
    }

    return jsonResponse({
      success: true,
      competitions: data ?? [],
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Internal server error" },
      500,
    );
  }
});
