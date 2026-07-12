<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索零件" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增零件</el-button>
      <el-button @click="handleExport">导出</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="partNo" label="零件编号" width="120" />
      <el-table-column prop="partName" label="零件名称" min-width="150" />
      <el-table-column prop="specification" label="规格" width="100" />
      <el-table-column prop="material" label="材料" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty><el-empty description="暂无数据" /></template>
    </el-table>
    <Pagination v-model:page="query.page" v-model:size="query.size" :total="total" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑零件' : '新增零件'" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="零件编号" prop="partNo"><el-input v-model="form.partNo" /></el-form-item>
        <el-form-item label="零件名称" prop="partName"><el-input v-model="form.partName" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="form.specification" /></el-form-item>
        <el-form-item label="材料"><el-input v-model="form.material" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getPartPage, createPart, updatePart, deletePart } from '@/api/modules/part'
import { exportTable } from '@/utils'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ id: null as any, partNo: '', partName: '', specification: '', material: '', description: '' })
const rules = { partNo: [{ required: true, message: '请输入编号', trigger: 'blur' }], partName: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

async function fetchData() { loading.value = true; try { const res: any = await getPartPage(query); tableData.value = res.records || []; total.value = res.total || 0 } catch (e) {} finally { loading.value = false } }
function resetQuery() { query.page = 1; query.keyword = ''; fetchData() }
function openDialog(row?: any) { isEdit.value = !!row; if (row) { form.id = row.id; form.partNo = row.partNo; form.partName = row.partName; form.specification = row.specification; form.material = row.material; form.description = row.description || '' }; dialogVisible.value = true }
function resetForm() { form.id = null; form.partNo = ''; form.partName = ''; form.specification = ''; form.material = ''; form.description = '' }
async function handleSubmit() { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; submitLoading.value = true; try { if (isEdit.value) { await updatePart(form); ElMessage.success('更新成功') } else { await createPart(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false } }
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deletePart(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
function handleExport() { exportTable(tableData.value, [{ prop: 'partNo', label: '编号' }, { prop: 'partName', label: '名称' }, { prop: 'material', label: '材料' }], '零件列表') }
onMounted(() => fetchData())
</script>
