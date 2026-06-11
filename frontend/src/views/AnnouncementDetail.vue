<template>
  <div class="page-card" v-if="announcement">
    <h2>{{ announcement.title }}</h2>
    <p>{{ announcement.content }}</p>
    <p>浏览量：{{ announcement.views }}</p>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { getAnnouncement } from '../api/announcements';

const route = useRoute();
const announcement = ref(null);

const load = async () => {
  announcement.value = await getAnnouncement(route.params.id);
};

onMounted(load);
</script>
