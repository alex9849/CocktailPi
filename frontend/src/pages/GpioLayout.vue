<template>
  <q-page class="page-content" padding>
    <q-btn-toggle
      :model-value="$route.name"
      @update:model-value="name => $router.push({ name })"
      no-caps
      rounded
      unelevated
      toggle-color="primary"
      toggle-text-color="primary"
      class="bg-card-body text-card-body q-mb-md"
      :options="[
        { value: 'gpiomanagement', label: $t('page.gpio_mgmt.headline') },
        { value: 'i2cmanagement', label: $t('page.i2c_mgmt.headline') },
        { value: 'eventmanagement', label: $t('page.event_mgmt.headline') }
      ]"
    />
    <router-view />
  </q-page>
</template>
