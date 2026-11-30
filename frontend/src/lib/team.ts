/** Cliente da página "Equipe IA": chama POST /api/equipe no backend Spring Boot. */

export type TeamMember = { id: number; role: string; reason: string };
export type TeamRecommendation = { strategy: string; team: TeamMember[]; threats: string[] };
export type TeamResult = { ok: true; data: TeamRecommendation } | { ok: false; error: string };

export type TeamRequest = { opponent: string; pokemonIds: number[]; teamSize: number };

export async function recommendTeam(body: TeamRequest): Promise<TeamResult> {
  try {
    const res = await fetch("/api/equipe", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    const json = await res.json().catch(() => null);
    if (json && typeof json.ok === "boolean") return json as TeamResult;
    // Erros de validação da API vêm no formato { status, message }.
    return { ok: false, error: json?.message ?? "O backend não respondeu. Ele está rodando em http://localhost:8080?" };
  } catch {
    return { ok: false, error: "Não foi possível conectar ao backend. Ele está rodando em http://localhost:8080?" };
  }
}
