<template>
  <router-view></router-view>

  <!-- Aviso enquanto o usuário estiver usando uma senha padrão (ex.: admin123) -->
  <aside
    v-if="mostrarAviso"
    class="aviso-senha"
    role="alert"
    aria-live="polite"
  >
    <span class="aviso-icone" aria-hidden="true">!</span>
    <div class="aviso-texto">
      <strong>Você está usando uma senha padrão</strong>
      <span v-if="isAdmin"
        >Ela é pública e qualquer pessoa pode entrar com ela. Troque-a agora.</span
      >
      <span v-else
        >Ela é pública. Peça a um administrador para definir uma nova senha.</span
      >
    </div>
    <button
      v-if="isAdmin"
      type="button"
      class="aviso-acao"
      @click="irParaUsuarios"
    >
      Trocar senha
    </button>
    <button
      type="button"
      class="aviso-fechar"
      @click="dispensado = true"
      aria-label="Fechar aviso"
    >
      ×
    </button>
  </aside>
</template>

<script>
import { computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { senhaPadrao } from "./services/sessao";

export default {
  setup() {
    const route = useRoute();
    const router = useRouter();
    // Fechar esconde o aviso até a próxima vez que a página for carregada
    const dispensado = ref(false);

    const isAdmin = computed(() => {
      route.fullPath; // reavalia ao trocar de tela (o perfil muda no login)
      return localStorage.getItem("perfil") === "ADMIN";
    });
    const mostrarAviso = computed(
      () =>
        senhaPadrao.value &&
        !dispensado.value &&
        route.path !== "/login" &&
        !!localStorage.getItem("token"),
    );

    function irParaUsuarios() {
      router.push("/usuarios");
    }

    return { mostrarAviso, isAdmin, dispensado, irParaUsuarios };
  },
};
</script>

<style>
.aviso-senha {
  position: fixed;
  right: 20px;
  bottom: 20px;
  z-index: 50;
  max-width: 420px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 14px 14px 16px;
  background: #1c1c1c;
  color: #f2f2f2;
  border-radius: 14px;
  box-shadow: 0 12px 30px #00000033;
  font-size: 13px;
  line-height: 1.4;
}
.aviso-icone {
  flex: none;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #f2c94c;
  color: #1c1c1c;
  font-weight: 800;
}
.aviso-texto {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.aviso-texto span {
  color: #c9c9c9;
}
.aviso-acao {
  flex: none;
  border: 0;
  border-radius: 9px;
  padding: 8px 12px;
  background: #fff;
  color: #1c1c1c;
  font-weight: 700;
  font-size: 12px;
  cursor: pointer;
}
.aviso-acao:hover {
  background: #ececec;
}
.aviso-fechar {
  flex: none;
  border: 0;
  background: transparent;
  color: #9a9a9a;
  font-size: 18px;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  cursor: pointer;
}
.aviso-fechar:hover {
  background: #2e2e2e;
  color: #fff;
}
.aviso-acao:focus-visible,
.aviso-fechar:focus-visible {
  outline: 2px solid #f2c94c;
  outline-offset: 2px;
}
@media (max-width: 560px) {
  .aviso-senha {
    left: 16px;
    right: 16px;
    bottom: 16px;
    max-width: none;
    flex-wrap: wrap;
  }
}
</style>
