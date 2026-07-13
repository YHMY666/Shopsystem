<template>
  <footer class="common-footer">
    <div class="footer-content">
      <slot>
        <div class="footer-info">
          <p>&copy; {{ currentYear }} Shopping Management System. All Rights Reserved.</p>
          <p class="contact-info">
            <span>客服电话: 400-123-4567</span>
            <span class="divider">|</span>
            <span>邮箱: service@shopping.com</span>
          </p>
        </div>
      </slot>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue'

const currentYear = computed(() => new Date().getFullYear())
</script>

<style scoped lang="scss">
.common-footer {
  background: #333;
  color: white;
  padding: 20px 0;

  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    text-align: center;

    .footer-info {
      p {
        margin: 8px 0;
        color: #ccc;
        font-size: 14px;
      }

      .contact-info {
        .divider {
          margin: 0 10px;
          color: #666;
        }
      }
    }
  }
}
</style>