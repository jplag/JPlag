<template>
  <div class="flex h-screen text-center">
    <div class="w-screen">
      <div>
        <img
          v-if="uiStore().useDarkMode"
          class="mx-auto mt-32 h-auto w-60"
          src="@/assets/jplag-light-transparent.png"
          alt="JPlag Logo"
        />
        <img
          v-else
          class="mx-auto mt-32 h-auto w-60"
          src="@/assets/jplag-dark-transparent.png"
          alt="JPlag Logo"
        />
      </div>
      <ContainerComponent class="mx-auto mt-10 flex w-fit max-w-5xl flex-col gap-2 p-5">
        <div class="space-y-2">
          <h3 class="text-2xl font-bold">There was an Error!</h3>
          <p class="text-xl">{{ message }}</p>
        </div>
        <RouterLink
          :to="{
            name: to
          }"
        >
          <InteractableComponent class="border-accent-dark! bg-accent-light/50! mx-auto mt-2 w-fit">
            {{ routerInfo }}
          </InteractableComponent>
        </RouterLink>

        <span v-if="isDevMode">
          <input
            id="skip-page"
            :checked="doSkip"
            type="checkbox"
            @change="(e) => setSkipMode((e.target as HTMLInputElement).checked)"
          />
          <label for="skip-page">Skip Error Page in Dev Mode</label>
        </span>
      </ContainerComponent>
    </div>
  </div>
</template>

<script setup lang="ts">
import { router } from '@/router'
import { uiStore } from '@/stores/uiStore'
import { ContainerComponent, InteractableComponent } from '@jplag/ui-components/base'
import { onErrorCaptured, ref } from 'vue'

const props = defineProps({
  message: {
    type: String,
    required: true
  },
  to: {
    type: String,
    required: false,
    default: 'FileUploadView'
  },
  routerInfo: {
    type: String,
    required: false,
    default: 'Back to file upload page'
  }
})

onErrorCaptured((error) => {
  console.error(error)
  alert(
    'An error occurred that could not be handled. Please check the console for more information.'
  )
  return false
})

const SKIP_KEY = 'jplag:skip-error-page'

const isDevMode = ref(import.meta.env.DEV)
const doSkip = ref(localStorage.getItem(SKIP_KEY) === 'true')

if (isDevMode.value && doSkip.value) {
  console.warn(
    `Auto redirected to ${props.to} for error ${props.message}\nTo turn this off: Delete ${SKIP_KEY} from the pages local storage`
  )
  void router.push({ name: props.to })
}

function setSkipMode(doSkip: boolean) {
  localStorage.setItem(SKIP_KEY, doSkip + '')
}
</script>
