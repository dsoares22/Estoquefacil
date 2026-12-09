import { computed, onMounted, reactive, ref } from "vue";
import Navbar from "../../components/Navbar/Navbar.vue";
import api from "../../services/api";

export default {
  components: { Navbar },
  setup() {
    const categorias = ref([]),
      produtos = ref([]),
      busca = ref(""),
      carregando = ref(false),
      salvando = ref(false),
      modalAberto = ref(false),
      editandoId = ref(null),
      excluindoId = ref(null),
      erro = ref(""),
      erroModal = ref(""),
      sucesso = ref("");
    const form = reactive({ nome: "" });

    const iniciais = computed(() =>
      (localStorage.getItem("nome") || "U")
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((p) => p[0]?.toUpperCase())
        .join(""),
    );
    const filtradas = computed(() => {
      const termo = busca.value.toLocaleLowerCase("pt-BR");
      return categorias.value.filter((c) =>
        (c.nome || "").toLocaleLowerCase("pt-BR").includes(termo),
      );
    });
    const totalProdutos = (id) =>
      produtos.value.filter((p) => p.categoriaId === id).length;

    async function carregar() {
      carregando.value = true;
      erro.value = "";
      try {
        const [cats, prods] = await Promise.all([
          api.get("/categorias"),
          api.get("/produtos"),
        ]);
        categorias.value = Array.isArray(cats.data) ? cats.data : [];
        produtos.value = Array.isArray(prods.data) ? prods.data : [];
      } catch (e) {
        erro.value =
          e.response?.data?.message ||
          "Não foi possível carregar as categorias. Confira a conexão com a API.";
      } finally {
        carregando.value = false;
      }
    }
    function abrirFormulario() {
      form.nome = "";
      editandoId.value = null;
      erroModal.value = "";
      sucesso.value = "";
      modalAberto.value = true;
    }
    function abrirEdicao(categoria) {
      form.nome = categoria.nome || "";
      editandoId.value = categoria.id;
      erroModal.value = "";
      sucesso.value = "";
      modalAberto.value = true;
    }
    async function salvar() {
      if (salvando.value) return;
      salvando.value = true;
      erroModal.value = "";
      try {
        if (editandoId.value) {
          await api.put(`/categorias/${editandoId.value}`, { nome: form.nome });
          sucesso.value = "Categoria atualizada com sucesso.";
        } else {
          await api.post("/categorias", { nome: form.nome });
          sucesso.value = "Categoria cadastrada com sucesso.";
        }
        modalAberto.value = false;
        await carregar();
      } catch (e) {
        erroModal.value =
          e.response?.data?.message || "Não foi possível salvar a categoria.";
      } finally {
        salvando.value = false;
      }
    }
    async function excluir(categoria) {
      if (excluindoId.value) return;
      const ok = window.confirm(
        `Excluir a categoria "${categoria.nome}"?\n\nEssa ação não pode ser desfeita.`,
      );
      if (!ok) return;
      excluindoId.value = categoria.id;
      erro.value = "";
      sucesso.value = "";
      try {
        await api.delete(`/categorias/${categoria.id}`);
        sucesso.value = "Categoria excluída com sucesso.";
        await carregar();
      } catch (e) {
        erro.value =
          e.response?.data?.message || "Não foi possível excluir a categoria.";
      } finally {
        excluindoId.value = null;
      }
    }

    onMounted(carregar);
    return {
      categorias,
      busca,
      carregando,
      salvando,
      modalAberto,
      editandoId,
      excluindoId,
      erro,
      erroModal,
      sucesso,
      form,
      iniciais,
      filtradas,
      totalProdutos,
      carregar,
      abrirFormulario,
      abrirEdicao,
      salvar,
      excluir,
    };
  },
};
