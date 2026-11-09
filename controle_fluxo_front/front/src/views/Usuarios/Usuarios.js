import { computed, onMounted, reactive, ref } from "vue";
import Navbar from "../../components/Navbar/Navbar.vue";
import api from "../../services/api";
import { definirSenhaPadrao } from "../../services/sessao";

const novoForm = () => ({
  nome: "",
  email: "",
  senha: "",
  perfil: "OPERADOR",
});

export default {
  components: { Navbar },
  setup() {
    const usuarios = ref([]),
      busca = ref(""),
      carregando = ref(false),
      salvando = ref(false),
      modalAberto = ref(false),
      editandoId = ref(null),
      excluindoId = ref(null),
      erro = ref(""),
      erroModal = ref(""),
      sucesso = ref("");
    const form = reactive(novoForm());
    const usuarioLogadoId = Number(localStorage.getItem("usuarioId"));

    const iniciais = computed(() =>
      (localStorage.getItem("nome") || "U")
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((p) => p[0]?.toUpperCase())
        .join(""),
    );
    const totalAdmins = computed(
      () => usuarios.value.filter((u) => u.perfil === "ADMIN").length,
    );
    const filtrados = computed(() => {
      const termo = busca.value.toLocaleLowerCase("pt-BR");
      return usuarios.value.filter((u) =>
        `${u.nome || ""} ${u.email || ""}`
          .toLocaleLowerCase("pt-BR")
          .includes(termo),
      );
    });
    const data = (v) =>
      v
        ? new Intl.DateTimeFormat("pt-BR", { dateStyle: "short" }).format(
            new Date(v),
          )
        : "—";

    function mensagemErro(e, padrao) {
      if (e.response?.status === 403) {
        return "Apenas administradores podem gerenciar usuários. Saia e entre novamente se o seu perfil mudou.";
      }
      return e.response?.data?.message || padrao;
    }

    async function carregar() {
      carregando.value = true;
      erro.value = "";
      try {
        const { data: lista } = await api.get("/usuarios");
        usuarios.value = Array.isArray(lista) ? lista : [];
      } catch (e) {
        erro.value = mensagemErro(e, "Não foi possível carregar os usuários.");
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
    function abrirEdicao(usuario) {
      Object.assign(form, {
        nome: usuario.nome || "",
        email: usuario.email || "",
        senha: "",
        perfil: usuario.perfil || "OPERADOR",
      });
      editandoId.value = usuario.id;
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
          await api.put(`/usuarios/${editandoId.value}`, { ...form });
          // Mantém o nome exibido no avatar em dia ao editar o próprio usuário
          if (editandoId.value === usuarioLogadoId) {
            localStorage.setItem("nome", form.nome);
            // Trocou a própria senha: some o aviso de senha padrão
            if (form.senha) definirSenhaPadrao(false);
          }
          sucesso.value = "Usuário atualizado com sucesso.";
        } else {
          await api.post("/usuarios", { ...form });
          sucesso.value = "Usuário cadastrado com sucesso.";
        }
        modalAberto.value = false;
        await carregar();
      } catch (e) {
        erroModal.value = mensagemErro(e, "Não foi possível salvar o usuário.");
      } finally {
        salvando.value = false;
      }
    }
    async function excluir(usuario) {
      if (excluindoId.value) return;
      const ok = window.confirm(
        `Excluir o usuário "${usuario.nome}" (${usuario.email})?\n\nEle perderá o acesso ao sistema.`,
      );
      if (!ok) return;
      excluindoId.value = usuario.id;
      erro.value = "";
      sucesso.value = "";
      try {
        await api.delete(`/usuarios/${usuario.id}`);
        sucesso.value = "Usuário excluído com sucesso.";
        await carregar();
      } catch (e) {
        erro.value = mensagemErro(e, "Não foi possível excluir o usuário.");
      } finally {
        excluindoId.value = null;
      }
    }

    onMounted(carregar);
    return {
      usuarios,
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
      usuarioLogadoId,
      iniciais,
      totalAdmins,
      filtrados,
      data,
      carregar,
      abrirFormulario,
      abrirEdicao,
      salvar,
      excluir,
    };
  },
};
