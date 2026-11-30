import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router";
import { afterEach, describe, expect, it, vi } from "vitest";
import App from "../App";
import { DataProvider } from "../context/DataProvider";
import { PokedexProvider } from "../context/PokedexProvider";
import { ToastProvider } from "../context/ToastProvider";
import { mockApi } from "./fixtures";

function renderApp(route = "/") {
  return render(
    <MemoryRouter initialEntries={[route]}>
      <PokedexProvider>
        <ToastProvider>
          <DataProvider>
            <App />
          </DataProvider>
        </ToastProvider>
      </PokedexProvider>
    </MemoryRouter>,
  );
}

const searchBox = () => screen.getByLabelText("Pesquisar Pokémon por nome ou ID");

afterEach(() => vi.restoreAllMocks());

describe("Pokédex com dados da API", () => {
  it("carrega os Pokémon da API", async () => {
    const fetchMock = mockApi();
    renderApp();
    expect(screen.getByText("Carregando a Pokédex…")).toBeInTheDocument();
    expect(await screen.findByText("9 de 9 Pokémon")).toBeInTheDocument();
    expect(fetchMock).toHaveBeenCalledWith("/api/pokemons", expect.anything());
  });

  it("avisa quando o backend está desligado", async () => {
    mockApi({ offline: true });
    renderApp();
    expect(await screen.findByText("Sem conexão com a API")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Tentar de novo" })).toBeInTheDocument();
  });

  it("a pesquisa atualiza a lista enquanto o usuário digita", async () => {
    mockApi();
    renderApp();
    await screen.findByText("9 de 9 Pokémon");
    await userEvent.type(searchBox(), "Bulba");
    expect(screen.getByText("1 de 9 Pokémon")).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "Bulbasaur" })).toBeInTheDocument();
  });

  it("avisa quando nenhum Pokémon é encontrado", async () => {
    mockApi();
    renderApp();
    await screen.findByText("9 de 9 Pokémon");
    await userEvent.type(searchBox(), "Agumon");
    expect(screen.getByText("Nenhum Pokémon encontrado")).toBeInTheDocument();
  });

  it("filtra por tipo", async () => {
    mockApi();
    renderApp();
    await screen.findByText("9 de 9 Pokémon");
    await userEvent.click(screen.getByRole("button", { name: "Dragon" }));
    expect(screen.getByText("2 de 9 Pokémon")).toBeInTheDocument();
  });

  it("abre os detalhes ao clicar em um Pokémon", async () => {
    mockApi();
    renderApp();
    await userEvent.click(await screen.findByRole("heading", { name: "Pikachu" }));
    const dialog = screen.getByRole("dialog", { name: "Pikachu" });
    expect(dialog).toHaveTextContent("Velocidade");
    expect(await within(dialog).findByText("Não foi possível carregar dados extras agora.")).toBeInTheDocument();
  });
});

describe("cadastro, edição e exclusão", () => {
  it("cadastra um Pokémon pela API", async () => {
    const fetchMock = mockApi();
    renderApp();
    await screen.findByText("9 de 9 Pokémon");

    await userEvent.click(screen.getByRole("button", { name: "＋ Novo Pokémon" }));
    const form = screen.getByRole("dialog", { name: "Novo Pokémon" });
    await userEvent.type(within(form).getByLabelText("Nome"), "Pikachu Rei");
    await userEvent.click(within(form).getByRole("button", { name: "Electric" }));
    await userEvent.click(within(form).getByRole("button", { name: "Cadastrar" }));

    expect(await screen.findByText("Pikachu Rei cadastrado com o número #152!")).toBeInTheDocument();
    expect(screen.getByText("10 de 10 Pokémon")).toBeInTheDocument();
    const post = fetchMock.mock.calls.find(([, init]) => init?.method === "POST");
    expect(JSON.parse(String(post?.[1]?.body))).toMatchObject({ name: "Pikachu Rei", types: ["Electric"] });
  });

  it("não envia o formulário sem nome", async () => {
    mockApi();
    renderApp();
    await screen.findByText("9 de 9 Pokémon");
    await userEvent.click(screen.getByRole("button", { name: "＋ Novo Pokémon" }));
    const form = screen.getByRole("dialog", { name: "Novo Pokémon" });
    await userEvent.click(within(form).getByRole("button", { name: "Cadastrar" }));
    expect(within(form).getByText("Informe o nome")).toBeInTheDocument();
  });

  it("edita um Pokémon pela API", async () => {
    mockApi();
    renderApp();
    await userEvent.click(await screen.findByRole("heading", { name: "Charmander" }));
    await userEvent.click(screen.getByRole("button", { name: "✏️ Editar" }));

    const form = screen.getByRole("dialog", { name: "Editar Charmander" });
    const name = within(form).getByLabelText("Nome");
    await userEvent.clear(name);
    await userEvent.type(name, "Charmander Shiny");
    await userEvent.click(within(form).getByRole("button", { name: "Salvar alterações" }));

    expect(await screen.findByText("Charmander Shiny atualizado!")).toBeInTheDocument();
    expect(screen.getByRole("dialog", { name: "Charmander Shiny" })).toBeInTheDocument();
  });

  it("exclui um Pokémon depois de confirmar", async () => {
    mockApi();
    renderApp();
    await userEvent.click(await screen.findByRole("heading", { name: "Mew" }));
    await userEvent.click(screen.getByRole("button", { name: "🗑️ Excluir" }));
    await userEvent.click(screen.getByRole("button", { name: "🗑️ Sim, excluir" }));

    expect(await screen.findByText("Mew foi excluído da Pokédex.")).toBeInTheDocument();
    expect(screen.getByText("8 de 8 Pokémon")).toBeInTheDocument();
    expect(screen.queryByRole("heading", { name: "Mew" })).not.toBeInTheDocument();
  });
});

describe("outras páginas", () => {
  it("lista os treinadores vindos da API", async () => {
    mockApi();
    renderApp("/treinadores");
    expect(await screen.findByRole("heading", { name: "Ash" })).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "Lance" })).toBeInTheDocument();
  });

  it("mostra 404 para endereços inexistentes", () => {
    mockApi();
    renderApp("/nao-existe");
    expect(screen.getByText("404")).toBeInTheDocument();
  });
});
