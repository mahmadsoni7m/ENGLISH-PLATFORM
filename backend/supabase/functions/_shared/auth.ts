import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

export function createSupabaseClient(authHeader: string) {
  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const supabaseAnonKey = Deno.env.get("SUPABASE_ANON_KEY");

  if (!supabaseUrl || !supabaseAnonKey) {
    throw new Error("Supabase environment is not configured");
  }

  return createClient(supabaseUrl, supabaseAnonKey, {
    global: {
      headers: {
        Authorization: authHeader,
      },
    },
    auth: {
      persistSession: false,
      autoRefreshToken: false,
      detectSessionInUrl: false,
    },
  });
}

export async function getAuthenticatedUser(req: Request) {
  const authHeader = req.headers.get("Authorization");

  if (!authHeader || !authHeader.startsWith("Bearer ")) {
    return {
      user: null,
      error: "Authorization token is required",
    };
  }

  try {
    const supabase = createSupabaseClient(authHeader);

    const { data, error } = await supabase.auth.getUser();

    if (error || !data.user) {
      return {
        user: null,
        error: "Invalid or expired authentication token",
      };
    }

    return {
      user: data.user,
      error: null,
    };
  } catch {
    return {
      user: null,
      error: "Authentication service unavailable",
    };
  }
}
