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
    const lessonId = body.lesson_id;

    if (
      typeof lessonId !== "string" ||
      !/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(lessonId)
    ) {
      return jsonResponse(
        { success: false, message: "ID-и дарс нодуруст аст." },
        400,
      );
    }

    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const { data, error } = await supabase.rpc(
      "get_lesson_detail",
      { p_lesson_id: lessonId },
    );

    if (error) {
      return jsonResponse(
        { success: false, message: "Хатогӣ ҳангоми гирифтани дарс." },
        500,
      );
    }

    return jsonResponse(data);
  } catch {
    return jsonResponse(
      { success: false, message: "Internal server error" },
      500,
    );
  }
});
