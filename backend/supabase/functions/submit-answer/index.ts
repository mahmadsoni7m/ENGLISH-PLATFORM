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
    const exerciseId = body.exercise_id;
    const answer = body.answer;

    if (
      typeof exerciseId !== "string" ||
      typeof answer !== "string" ||
      !exerciseId.trim() ||
      !answer.trim()
    ) {
      return jsonResponse(
        { success: false, message: "Invalid request data" },
        400,
      );
    }

    const supabase = createSupabaseClient(
      req.headers.get("Authorization")!,
    );

    const { data, error } = await supabase.rpc(
      "submit_exercise_answer",
      {
        p_exercise_id: exerciseId,
        p_user_answer: answer,
      },
    );

    if (error) {
      return jsonResponse(
        { success: false, message: "Could not submit answer" },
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
