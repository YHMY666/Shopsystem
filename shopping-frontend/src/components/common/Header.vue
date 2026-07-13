<template>
  <header class="common-header">
    <div class="header-content">
      <div class="header-left">
        <slot name="left">
          <h1 class="logo">{{ title }}</h1>
        </slot>
      </div>
      <div class="header-center">
        <slot name="center"></slot>
      </div>
      <div class="header-right">
        <slot name="right"></slot>
      </div>
    </div>
  </header>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: 'Shopping System'
  }
})
</script>

<style scoped lang="scss">
.common-header {
  background: white;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;

  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 60px;
    padding: 0 20px;
    max-width: 1200px;
    margin: 0 auto;

    .header-left {
      flex: 1;

      .logo {
        margin: 0;
        font-size: 20px;
        color: var(--primary-color);
        font-weight: bold;
      }
    }

    .header-center {
      flex: 2;
      display: flex;
      justify-content: center;
    }

    .header-right {
      flex: 1;
      display: flex;
      justify-content: flex-end;
      align-items: center;
    }
  }
}
</style>