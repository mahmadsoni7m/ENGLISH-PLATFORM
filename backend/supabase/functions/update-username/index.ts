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
    const username = body?.username;

    if (typeof username !== "string") {
      return jsonResponse(
        { success: false, message: "Username is required" },
        400,
      );
    }

    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const { data, error } = await supabase.rpc(
      "update_my_username",
      {
        p_username: username,
      },
    );

    if (error) {
      const message = error.message ?? "";

      if (
        message.includes("already taken") ||
        message.includes("3-20")
      ) {
        return jsonResponse(
          { success: false, message },
          400,
        );
      }

      return jsonResponse(
        { success: false, message: "Could not update username" },
        500,
      );
    }

    return jsonResponse({
      success: true,
      username: data,
      message: "Username updated successfully",
    });
  } catch {
    return jsonResponse(
      { success: false, message: "Invalid request" },
      400,
    );
  }
});
