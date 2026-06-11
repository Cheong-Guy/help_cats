<template>
  <div class="page-card" v-if="cat">
    <el-descriptions title="猫咪档案" :column="2" border>
      <el-descriptions-item label="名称">{{ cat.name || '未命名' }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ cat.status }}</el-descriptions-item>
      <el-descriptions-item label="性别">{{ cat.gender }}</el-descriptions-item>
      <el-descriptions-item label="位置">{{ cat.location }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ cat.description }}</el-descriptions-item>
    </el-descriptions>

    <el-divider>救助/投喂记录</el-divider>
    <el-table :data="records">
      <el-table-column prop="type" label="类型" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>

    <el-divider>留言</el-divider>
    <el-form :model="commentForm">
      <el-form-item>
        <el-input v-model="commentForm.content" type="textarea" placeholder="写下你的留言" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitComment">发布</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="comments">
      <el-table-column prop="content" label="内容" />
      <el-table-column prop="likeCount" label="点赞" width="80" />
      <el-table-column label="操作" width="140">
        <template #default="scope">
          <el-button size="small" @click="like(scope.row.id)">点赞</el-button>
          <el-button size="small" type="danger" @click="unlike(scope.row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import { getCat } from '../api/cats';
import { listCatRescueRecords } from '../api/rescueRecords';
import { listComments, addComment, likeComment, unlikeComment } from '../api/comments';

const route = useRoute();
const cat = ref(null);
const records = ref([]);
const comments = ref([]);

const commentForm = reactive({
  content: ''
});

const loadDetail = async () => {
  const id = route.params.id;
  cat.value = await getCat(id);
  const recordData = await listCatRescueRecords(id, { page: 0, size: 10 });
  records.value = recordData.content || [];
  const commentData = await listComments(id, { page: 0, size: 10 });
  comments.value = commentData.content || [];
};

const submitComment = async () => {
  if (!commentForm.content) return;
  await addComment(route.params.id, { content: commentForm.content });
  commentForm.content = '';
  loadDetail();
};

const like = async (id) => {
  await likeComment(id);
  loadDetail();
};

const unlike = async (id) => {
  await unlikeComment(id);
  loadDetail();
};

onMounted(loadDetail);
</script>
