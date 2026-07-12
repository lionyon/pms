<template>
  <div class="app-container">
    <div class="search-form">
      <el-input v-model="query.keyword" placeholder="搜索供应商" clearable style="width: 200px" @keyup.enter="fetchData" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>
    <div class="table-operation">
      <el-button type="primary" @click="openDialog()">新增供应商</el-button>
      <el-button @click="handleExport">导出</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="supplierNo" label="供应商编号" width="120" />
      <el-table-column prop="supplierName" label="供应商名称" min-width="150" />
      <el-table-column prop="contact" label="联系人" width="100" />
      <el-table-column prop="phone" label="电话" width="120" />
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑供应商' : '新增供应商'" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="供应商编号" prop="supplierNo"><el-input v-model="form.supplierNo" /></el-form-item>
        <el-form-item label="供应商名称" prop="supplierName"><el-input v-model="form.supplierName" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contact" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination.vue'
import { getSupplierPage, createSupplier, updateSupplier, deleteSupplier } from '@/api/modules/supplier'
import { exportTable } from '@/utils'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isEdit = ref(false)
const formRef = ref(); const tableData = ref<any[]>([]); const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ id: null as any, supplierNo: '', supplierName: '', contact: '', phone: '', address: '' })
const rules = { supplierNo: [{ required: true, message: '请输入编号', trigger: 'blur' }], supplierName: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

async function fetchData() { loading.value = true; try { const res: any = await getSupplierPage(query); tableData.value = res.records || []; total.value = res.total || 0 } catch (e) {} finally { loading.value = false } }
function resetQuery() { query.page = 1; query.keyword = ''; fetchData() }
function openDialog(row?: any) { isEdit.value = !!row; if (row) { form.id = row.id; form.supplierNo = row.supplierNo; form.supplierName = row.supplierName; form.contact = row.contact; form.phone = row.phone; form.address = row.address || '' }; dialogVisible.value = true }
function resetForm() { form.id = null; form.supplierNo = ''; form.supplierName = ''; form.contact = ''; form.phone = ''; form.address = '' }
async function handleSubmit() { const valid = await formRef.value?.validate().catch(() => false); if (!valid) return; submitLoading.value = true; try { if (isEdit.value) { await updateSupplier(form); ElMessage.success('更新成功') } else { await createSupplier(form); ElMessage.success('创建成功') }; dialogVisible.value = false; fetchData() } catch (e: any) { ElMessage.error(e.message || '操作失败') } finally { submitLoading.value = false } }
async function handleDelete(id: number) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteSupplier(id); ElMessage.success('删除成功'); fetchData() } catch (e) {} }
function handleExport() { exportTable(tableData.value, [{ prop: 'supplierNo', label: '编号' }, { prop: 'supplierName', label: '名称' }, { prop: 'contact', label: '联系人' }], '供应商列表') }
onMounted(() => fetchData())
</script>
