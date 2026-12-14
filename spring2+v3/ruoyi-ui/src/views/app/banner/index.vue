<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="轮播图标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入轮播图标题" clearable style="width: 240px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
          <el-option label="启用" value="1" />
          <el-option label="禁用" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete">删除</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" :columns="columns"></right-toolbar>
    </el-row>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="bannerList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="columns.id.visible" />
      <el-table-column label="标题" align="center" prop="title" v-if="columns.title.visible" :show-overflow-tooltip="true" />
      <el-table-column label="图片" align="center" v-if="columns.imageUrl.visible" width="160">
        <template #default="scope">
          <div v-if="scope.row.imageUrl" style="position: relative; display: inline-block; cursor: pointer;">
            <el-image
              style="width: 120px; height: 60px"
              :src="getFirstImageUrl(scope.row.imageUrl)"
              fit="cover"
              :preview-src-list="getAllImageUrls(scope.row.imageUrl)"
              preview-teleported
            />
            <div v-if="getImageCount(scope.row.imageUrl) > 1" class="image-count-badge">
              +{{ getImageCount(scope.row.imageUrl) - 1 }}
            </div>
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" v-if="columns.status.visible">
        <template #default="scope">
          <el-switch v-model="scope.row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(scope.row)"></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createdAt" v-if="columns.createdAt.visible" width="160">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createdAt) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改轮播图对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="bannerRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入轮播图标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="图片" prop="imageUrl">
          <image-upload v-model="form.imageUrl" :limit="5" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" placeholder="请输入排序值（越大越靠前）" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts" name="Banner">
import { listBanner, getBanner, addBanner, updateBanner, delBanner, changeBannerStatus } from "@/api/app/banner";
import { parseTime } from "@/utils/ruoyi";
import { isExternal } from "@/utils/validate";
import { ElMessage, ElMessageBox } from "element-plus";

const { proxy } = getCurrentInstance() as any;

const bannerList = ref<any[]>([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<any[]>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

// 列显隐信息
const columns = ref<any>({
  id: { label: "ID", visible: false },
  title: { label: "标题", visible: true },
  imageUrl: { label: "图片", visible: true },
  status: { label: "状态", visible: true },
  createdAt: { label: "创建时间", visible: true },
});

const baseApi = import.meta.env.VITE_APP_BASE_API;

const data = reactive({
  form: {} as any,
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    title: undefined,
    status: undefined,
  },
  rules: {
    title: [{ required: true, message: "轮播图标题不能为空", trigger: "blur" }],
    imageUrl: [{ required: true, message: "图片不能为空", trigger: "change" }],
  },
});

const { queryParams, form, rules } = toRefs(data);

/** 查询轮播图列表 */
function getList() {
  loading.value = true;
  listBanner(queryParams.value).then((response: any) => {
    bannerList.value = response.rows || [];
    total.value = response.total || 0;
    loading.value = false;
  });
}

/** 取消按钮 */
function cancel() {
  open.value = false;
  reset();
}

/** 表单重置 */
function reset() {
  form.value = {
    id: undefined,
    title: undefined,
    imageUrl: undefined,
    sort: 0,
    status: 1,
  };
  proxy.resetForm("bannerRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/** 多选框选中数据 */
function handleSelectionChange(selection: any[]) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加轮播图";
}

/** 修改按钮操作 */
function handleUpdate(row?: any) {
  reset();
  const id = row?.id || ids.value;
  getBanner(id).then((response: any) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改轮播图";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["bannerRef"].validate((valid: boolean) => {
    if (valid) {
      if (form.value.id != undefined) {
        updateBanner(form.value).then((response) => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addBanner(form.value).then((response) => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row?: any) {
  const bannerIds = row?.id || ids.value;
  ElMessageBox.confirm('是否确认删除轮播图编号为"' + bannerIds + '"的数据项?', "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(function () {
    return delBanner(bannerIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 状态修改 */
function handleStatusChange(row: any) {
  const text = String(row.status) === "1" ? "启用" : "禁用";
  ElMessageBox.confirm('确认要"' + text + '"该轮播图吗?', "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return changeBannerStatus(row.id, row.status);
  }).then(() => {
    proxy.$modal.msgSuccess(text + "成功!");
  }).catch(() => {
    row.status = String(row.status) === "1" ? 0 : 1;
  });
}

/** 获取第一张图片URL */
function getFirstImageUrl(imageUrl: string) {
  if (!imageUrl) return "";
  const urls = imageUrl.split(",");
  return normalizeImageUrl(urls[0]);
}

/** 获取所有图片URL列表 */
function getAllImageUrls(imageUrl: string) {
  if (!imageUrl) return [];
  return imageUrl.split(",").map((item) => normalizeImageUrl(item));
}

/** 获取图片数量 */
function getImageCount(imageUrl: string) {
  if (!imageUrl) return 0;
  return imageUrl.split(",").length;
}

function normalizeImageUrl(url: string) {
  if (!url) return "";
  return isExternal(url) ? url : baseApi + url;
}

getList();
</script>

<style scoped>
.image-count-badge {
  position: absolute;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-top-left-radius: 4px;
  pointer-events: none;
}
/* 确保顶部搜索栏不换行 */
:deep(.el-form--inline) {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
}

:deep(.el-form-item) {
  flex-shrink: 0;
  margin-right: 16px;
  white-space: nowrap;
}
</style>
