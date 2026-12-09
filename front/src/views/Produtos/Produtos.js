import { computed, onMounted, reactive, ref } from "vue";
import Navbar from "../../components/Navbar/Navbar.vue";
import api from "../../services/api";
const novoForm = () => ({
  nome: "",
  sku: "",
  categoriaId: null,
  descricao: "",
  precoCusto: 0,
  precoVenda: 0,
  quantidadeAtual: 0,
  estoqueMinimo: 0,
});
export default {
  components: { Navbar },
  setup() {
    const produtos = ref([]),
      busca = ref(""),
      filtro = ref("todos"),
      carregando = ref(false),
      salvando = ref(false),
      modalAberto = ref(false),
      erro = ref(""),
      erroModal = ref(""),
      sucesso = ref(""),
      editandoId = ref(null),
      excluindoId = ref(null),
      categorias = ref([]);
    const form = reactive(novoForm());
    const iniciais = computed(() =>
      (localStorage.getItem("nome") || "U")
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((p) => p[0]?.toUpperCase())
        .join(""),
    );
    const emEstoque = computed(
      () => produtos.value.filter((p) => Number(p.quantidadeAtual) > 0).length,
    );
    const estoqueBaixo = computed(
      () =>
        produtos.value.filter(
          (p) =>
            Number(p.quantidadeAtual) > 0 &&
            Number(p.quantidadeAtual) <= Number(p.estoqueMinimo),
        ).length,
    );
    const unidades = computed(() =>
      produtos.value.reduce((n, p) => n + Number(p.quantidadeAtual || 0), 0),
    );
    const filtrados = computed(() =>
      produtos.value.filter((p) => {
        const termo = busca.value.toLocaleLowerCase("pt-BR");
        const corresponde = `${p.nome || ""} ${p.sku || ""}`
          .toLocaleLowerCase("pt-BR")
          .includes(termo);
        return (
          corresponde &&
          (filtro.value === "todos" ||
            (filtro.value === "baixo" &&
              Number(p.quantidadeAtual) > 0 &&
              Number(p.quantidadeAtual) <= Number(p.estoqueMinimo)) ||
            (filtro.value === "sem" && Number(p.quantidadeAtual) <= 0))
        );
      }),
    );
    const moeda = (v) =>
      new Intl.NumberFormat("pt-BR", {
        style: "currency",
        currency: "BRL",
      }).format(Number(v || 0));
    const statusClasse = (p) =>
      Number(p.quantidadeAtual) <= 0
        ? "empty"
        : Number(p.quantidadeAtual) <= Number(p.estoqueMinimo)
          ? "low"
          : "ok";
    const statusTexto = (p) =>
      ({ empty: "Sem estoque", low: "Estoque baixo", ok: "Disponível" })[
        statusClasse(p)
      ];
    const nomeCategoria = (id) =>
      categorias.value.find((c) => c.id === id)?.nome || "—";
    async function carregarCategorias() {
      try {
        const { data } = await api.get("/categorias");
        categorias.value = Array.isArray(data) ? data : [];
      } catch {
        categorias.value = [];
      }
    }
    async function carregar() {
      carregando.value = true;
      erro.value = "";
      try {
        const [{ data }] = await Promise.all([
          api.get("/produtos"),
          carregarCategorias(),
        ]);
        produtos.value = Array.isArray(data) ? data : [];
      } catch (e) {
        erro.value =
          e.response?.data?.message ||
          "Não foi possível carregar os produtos. Confira a conexão com a API.";
      } finally {
        carregando.value = false;
      }
    }
    function abrirFormulario() {
      Object.assign(form, novoForm());
      editandoId.value = null;
      erroModal.value = "";
      sucesso.value = "";
      modalAberto.value = true;
    }
    function abrirEdicao(produto) {
      Object.assign(form, {
        nome: produto.nome || "",
        sku: produto.sku || "",
        categoriaId: produto.categoriaId ?? null,
        descricao: produto.descricao || "",
        precoCusto: Number(produto.precoCusto ?? 0),
        precoVenda: Number(produto.precoVenda ?? 0),
        quantidadeAtual: Number(produto.quantidadeAtual ?? 0),
        estoqueMinimo: Number(produto.estoqueMinimo ?? 0),
      });
      editandoId.value = produto.id;
      erroModal.value = "";
      sucesso.value = "";
      modalAberto.value = true;
    }
    async function excluir(produto) {
      if (excluindoId.value) return;
      const ok = window.confirm(
        `Excluir o produto "${produto.nome}"?\n\nEssa ação não pode ser desfeita.`,
      );
      if (!ok) return;
      excluindoId.value = produto.id;
      erro.value = "";
      sucesso.value = "";
      try {
        await api.delete(`/produtos/${produto.id}`);
        sucesso.value = "Produto excluído com sucesso.";
        await carregar();
      } catch (e) {
        erro.value =
          e.response?.data?.message || "Não foi possível excluir o produto.";
      } finally {
        excluindoId.value = null;
      }
    }
    async function salvar() {
      if (salvando.value) return;
      if (!/^[0-9]+$/.test(form.sku)) {
        erroModal.value = "O código do produto deve conter apenas números.";
        return;
      }
      salvando.value = true;
      erroModal.value = "";
      try {
        if (editandoId.value) {
          await api.put(`/produtos/${editandoId.value}`, { ...form });
          sucesso.value = "Produto atualizado com sucesso.";
        } else {
          await api.post("/produtos", { ...form });
          sucesso.value = "Produto cadastrado com sucesso.";
        }
        modalAberto.value = false;
        await carregar();
      } catch (e) {
        erroModal.value =
          e.response?.data?.message ||
          (editandoId.value
            ? "Não foi possível salvar as alterações."
            : "Não foi possível cadastrar o produto.");
      } finally {
        salvando.value = false;
      }
    }
    onMounted(carregar);
    return {
      produtos,
      busca,
      filtro,
      carregando,
      salvando,
      modalAberto,
      erro,
      erroModal,
      sucesso,
      editandoId,
      excluindoId,
      categorias,
      nomeCategoria,
      form,
      iniciais,
      emEstoque,
      estoqueBaixo,
      unidades,
      filtrados,
      moeda,
      statusClasse,
      statusTexto,
      carregar,
      abrirFormulario,
      abrirEdicao,
      excluir,
      salvar,
    };
  },
};
