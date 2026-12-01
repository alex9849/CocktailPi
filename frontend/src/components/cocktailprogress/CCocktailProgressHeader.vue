<template>
  <div>
    <div class="row no-wrap items-center">
      <div
        class="relative-position"
        :style="{ width: imageSize + 'px', minWidth: imageSize + 'px', height: imageSize + 'px' }"
      >
        <q-img
          :src="imageUrl"
          :ratio="1"
          no-spinner
          class="fit rounded-borders"
          :class="{ 'cph-stopped': stopped }"
          alt=""
        />
        <q-badge
          rounded
          class="flex flex-center q-pa-none cph-badge"
          :class="{ 'cph-badge--pulse': isManual }"
          :color="badgeColor"
          :text-color="badgeColor === 'warning' ? 'black' : badgeColor"
          :style="{ width: badgeSize + 'px', height: badgeSize + 'px' }"
          aria-hidden="true"
        >
          <q-icon
            :name="stateIcon"
            :size="Math.round(badgeSize * 0.62) + 'px'"
          />
        </q-badge>
      </div>
      <div
        class="col q-pl-md"
        style="min-width: 0"
      >
        <div
          class="ellipsis"
          :class="large ? 'text-h6' : 'text-subtitle2 text-weight-bold'"
          :style="large && 'line-height: 1.3'"
        >
          {{ progress.recipe.name }}
        </div>
        <!-- screen readers get the state from the live region of the progress card -->
        <div
          class="text-body2"
          :class="{ 'text-weight-bold ellipsis': isManual && !large }"
          aria-hidden="true"
        >
          <template v-if="isRunning">
            <template
              v-for="(word, wordIndex) in waveWords"
              :key="wordIndex"
            >
              <span class="cph-word">
                <span
                  v-for="letter in word"
                  :key="letter.index"
                  class="cph-letter"
                  :style="{ animationDelay: (letter.index * 0.08) + 's' }"
                >{{ letter.char }}</span>
              </span>
              {{ ' ' }}
            </template>
          </template>
          <template v-else>
            {{ stateText }}
          </template>
        </div>
      </div>
      <slot />
    </div>
    <div
      class="row no-wrap items-center"
      :class="large ? 'q-mt-md' : 'q-mt-sm'"
    >
      <q-linear-progress
        class="col"
        :value="percent / 100"
        :size="large ? '8px' : '6px'"
        rounded
        color="card-body"
        track-color="card-header"
      />
      <div
        class="q-pl-sm text-weight-bold cp-percent"
        :class="large ? 'text-body2' : 'text-caption'"
      >{{ percent }}%</div>
    </div>
  </div>
</template>

<script>
import cocktailProgressState from '@/mixins/cocktailProgressState.js'

/**
 * Recipe image with a status badge, name, state text (letters wave while running) and the overall progress bar.
 * Header of the progress card (actions in the slot) and, `large`, of the production dialog.
 */
export default {
  name: 'CCocktailProgressHeader',
  mixins: [cocktailProgressState],
  props: {
    progress: {
      type: Object,
      required: true
    },
    large: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    imageSize () {
      return this.large ? 56 : 48
    },
    badgeSize () {
      return Math.round(this.imageSize * 0.45)
    },
    stopped () {
      return ['CANCELLED', 'ERROR'].includes(this.progress.state)
    },
    badgeColor () {
      if (this.isManual) {
        return 'warning'
      }
      return this.stopped ? 'card-item-group' : 'primary'
    },
    percent () {
      return Math.round(this.progress.progress || 0)
    },
    waveWords () {
      let index = 0
      return this.stateText.split(' ').map(word => Array.from(word).map(char => ({ char, index: index++ })))
    }
  }
}
</script>

<style scoped>
.cph-stopped {
  filter: grayscale(1);
  opacity: 0.7;
}

/* bottom right corner of the image; ring in the card colour, outline in the badge's text colour */
.cph-badge {
  position: absolute;
  right: -6px;
  bottom: -6px;
  box-shadow: 0 0 0 2px var(--q-card-body), inset 0 0 0 1px currentColor;
}

.cph-badge--pulse {
  animation: cph-pulse 1.6s ease-out infinite;
}

@keyframes cph-pulse {
  0% {
    box-shadow: 0 0 0 2px var(--q-card-body), inset 0 0 0 1px currentColor, 0 0 0 2px var(--q-warning);
  }
  100% {
    box-shadow: 0 0 0 2px var(--q-card-body), inset 0 0 0 1px currentColor, 0 0 0 10px transparent;
  }
}

.cph-word {
  display: inline-block;
  white-space: nowrap;
}

.cph-letter {
  display: inline-block;
  animation: cph-wave 2.5s ease-in-out infinite;
}

@keyframes cph-wave {
  0%, 50%, 100% {
    transform: translateY(0);
  }
  25% {
    transform: translateY(-3px);
  }
}

@media (prefers-reduced-motion: reduce) {
  .cph-badge--pulse,
  .cph-letter {
    animation: none;
  }
}
</style>
