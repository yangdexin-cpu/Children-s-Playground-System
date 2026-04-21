<script setup>
import { onMounted, ref } from "vue";

const activities = ref([]);
const announcements = ref([]);
const loading = ref(false);
const message = ref("");

const apiBase = "http://localhost:8080/api";

async function loadData() {
  loading.value = true;
  message.value = "";
  try {
    const [actRes, annRes] = await Promise.all([
      fetch(`${apiBase}/activities`),
      fetch(`${apiBase}/announcements`)
    ]);
    activities.value = await actRes.json();
    announcements.value = await annRes.json();
  } catch (error) {
    message.value = "加载失败，请先启动后端服务。";
  } finally {
    loading.value = false;
  }
}

async function book(id) {
  message.value = "";
  const res = await fetch(`${apiBase}/activities/${id}/book`, { method: "POST" });
  if (!res.ok) {
    const err = await res.json();
    message.value = err.message || "预约失败";
    return;
  }
  message.value = "预约成功，快来参加活动吧。";
  await loadData();
}

onMounted(loadData);
</script>

<template>
  <main class="container">
    <h1>童趣星球儿童乐园</h1>

    <section class="card">
      <h2>园区公告</h2>
      <ul>
        <li v-for="item in announcements" :key="item.id">
          <strong>{{ item.title }}：</strong>{{ item.content }}
        </li>
      </ul>
    </section>

    <section class="card">
      <h2>今日活动</h2>
      <p v-if="loading">正在加载活动...</p>
      <div v-else class="activity-list">
        <article v-for="item in activities" :key="item.id" class="activity-item">
          <h3>{{ item.name }}</h3>
          <p>适龄：{{ item.ageRange }}</p>
          <p>时段：{{ item.timeSlot }}</p>
          <p>名额：{{ item.booked }}/{{ item.capacity }}</p>
          <button :disabled="item.booked >= item.capacity" @click="book(item.id)">
            {{ item.booked >= item.capacity ? "已满" : "立即预约" }}
          </button>
        </article>
      </div>
    </section>

    <p v-if="message" class="message">{{ message }}</p>
  </main>
</template>
