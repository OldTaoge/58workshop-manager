<template>
  <div class="equipment">
    <el-card>
      <template #header>
        <div
          style="
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 10px;
          "
        >
          <span style="font-weight: bold">
            {{ currentTabTitle }}
          </span>
          <div
            v-if="activeTab === 'equipment'"
            style="display: flex; flex-wrap: wrap; gap: 10px"
          >
            <el-input
              v-model="searchKeyword"
              placeholder="搜索设备名称或编号"
              style="width: 200px"
              clearable
              @clear="loadEquipment"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button
                  icon="Search"
                  aria-label="搜索设备"
                  @click="handleSearch"
                />
              </template>
            </el-input>
            <el-button
              type="primary"
              @click="showAddDialog"
              v-if="!isReservationUser"
            >
              <el-icon><Plus /></el-icon>
              <span>添加设备</span>
            </el-button>
          </div>
          <div
            v-else-if="activeTab === 'consumables'"
            style="
              display: flex;
              align-items: center;
              gap: 10px;
              flex-wrap: wrap;
            "
          >
            <el-input
              v-model="consumableSearchKeyword"
              placeholder="搜索耗材名称或编码"
              style="width: 220px"
              clearable
              @clear="handleConsumableSearch"
              @keyup.enter="handleConsumableSearch"
            >
              <template #append>
                <el-button icon="Search" aria-label="搜索耗材" @click="handleConsumableSearch" />
              </template>
            </el-input>
            <el-button
              type="primary"
              @click="showConsumableDialog"
              v-if="canManageConsumables"
            >
              <el-icon><Plus /></el-icon>
              <span>添加耗材</span>
            </el-button>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="设备列表" name="equipment">
          <div class="toolbar">
            <el-select v-model="equipmentFilters.state" aria-label="设备状态"
              ><el-option label="全部状态" value="all" /><el-option
                label="可用"
                value="AVAILABLE" /><el-option
                label="使用中"
                value="IN_USE" /><el-option
                label="维护中"
                value="MAINTENANCE" /><el-option
                label="损坏"
                value="DAMAGED" /><el-option
                label="已报废"
                value="RETIRED" /></el-select
            ><el-select
              v-model="equipmentFilters.category"
              placeholder="全部类别"
              clearable
              aria-label="设备类别"
              ><el-option
                v-for="category in equipmentCategories"
                :key="category"
                :label="category"
                :value="category" /></el-select
            ><el-button @click="resetEquipmentFilters">清空筛选</el-button><el-button :loading="equipmentLoading" @click="loadEquipment"
              >刷新设备</el-button
            ><span class="help-text"
              >共 {{ equipmentLoading || equipmentError ? '—' : filteredEquipmentList.length }} 台</span
            >
          </div>
          <el-alert
            v-if="equipmentError"
            :title="equipmentError"
            type="error"
            :closable="false"
          />
          <div v-if="!equipmentError" class="task-cards mobile-list" v-loading="equipmentLoading">
            <article
              v-for="row in pagedEquipment"
              :key="row.id"
              class="task-card"
            >
              <h3>
                {{ row.equipmentName }}
                <el-tag :type="getStatusType(row.status)">{{
                  getStatusText(row.status)
                }}</el-tag>
              </h3>
              <p>
                {{ row.equipmentCode }} · {{ row.category }} ·
                {{ row.location }}
              </p>
              <div class="card-actions">
                <el-button @click="handleViewDetails(row)">详情</el-button
                ><el-button
                  v-if="isReservationUser"
                  type="primary"
                  :disabled="row.status !== 'AVAILABLE'"
                  @click="handleUseEquipment(row)"
                  >使用设备</el-button
                ><el-button v-else @click="handleEdit(row)">编辑</el-button>
              </div>
            </article>
            <el-empty
              v-if="
                !equipmentLoading && !equipmentError && !pagedEquipment.length
              "
              description="没有符合条件的设备，请调整筛选"
            />
          </div>
          <el-table
            v-if="!equipmentError"
            class="desktop-list"
            :data="pagedEquipment"
            border
            stripe
            v-loading="equipmentLoading"
            style="width: 100%"
          >
            <!--            <el-table-column prop="id" label="ID" width="60" />-->
            <el-table-column
              prop="equipmentCode"
              label="设备编号"
              min-width="120"
            />
            <el-table-column
              prop="equipmentName"
              label="设备名称"
              min-width="120"
            />
            <el-table-column prop="category" label="类别" min-width="100" />
            <el-table-column prop="model" label="型号" min-width="100" />
            <el-table-column prop="manufacturer" label="厂商" min-width="100" />
            <el-table-column prop="location" label="位置" min-width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <template v-if="!isReservationUser">
                  <el-button size="small" @click="handleEdit(row)"
                    >编辑</el-button
                  >
                  <el-button
                    size="small"
                    type="primary"
                    @click="handleViewDetails(row)"
                    >详情</el-button
                  >
                  <el-button
                    size="small"
                    type="danger"
                    @click="handleDelete(row)"
                    >删除</el-button
                  >
                </template>
                <template v-else>
                  <el-button
                    size="small"
                    type="primary"
                    @click="handleViewDetails(row)"
                    >详情</el-button
                  >
                  <el-button
                    size="small"
                    type="success"
                    @click="handleUseEquipment(row)"
                    :disabled="row.status !== 'AVAILABLE'"
                  >
                    使用设备
                  </el-button>
                </template>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="!equipmentError" class="pagination-row">
            <el-pagination
              v-model:current-page="equipmentFilters.page"
              :total="filteredEquipmentList.length"
              :page-size="20"
              layout="total, prev, pager, next"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="维修工单" name="repairs" v-if="canManageConsumables">
          <div class="toolbar">
            <el-select v-model="repairStatus" aria-label="维修工单状态">
              <el-option label="全部工单" value="" /><el-option label="待处理" value="OPEN" /><el-option label="处理中" value="IN_PROGRESS" /><el-option label="已关闭" value="CLOSED" />
            </el-select>
            <el-button :loading="repairLoading" @click="loadRepairTickets">刷新工单</el-button>
            <span class="help-text">共 {{ repairTickets.length }} 条</span>
          </div>
          <el-alert v-if="repairError" :title="repairError" type="error" :closable="false" />
          <el-table :data="repairTickets" v-loading="repairLoading" border stripe empty-text="暂无维修工单">
            <el-table-column prop="equipment.equipmentName" label="设备" min-width="160" />
            <el-table-column prop="issue" label="问题" min-width="240" />
            <el-table-column prop="reportedBy.fullName" label="报修人" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }"><el-tag :type="row.status === 'CLOSED' ? 'success' : row.status === 'IN_PROGRESS' ? 'primary' : 'warning'">{{ row.status === 'CLOSED' ? '已关闭' : row.status === 'IN_PROGRESS' ? '处理中' : '待处理' }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="170"><template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template></el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }"><el-button v-if="row.status !== 'CLOSED'" size="small" type="success" @click="closeRepairTicket(row)">完成维修</el-button><el-button v-if="row.status === 'OPEN'" size="small" @click="startRepairTicket(row)">开始处理</el-button></template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane
          :label="isReservationUser ? '耗材借用' : '耗材管理'"
          name="consumables"
        >
          <div class="toolbar">
            <el-select v-model="equipmentFilters.stock" aria-label="耗材库存状态">
              <el-option label="全部库存" value="all" />
              <el-option label="有库存可借" value="available" />
              <el-option label="库存偏低" value="low" />
              <el-option label="已缺货" value="empty" />
              <el-option label="数量未知" value="unknown" />
            </el-select>
            <el-button @click="resetConsumableFilters">清空筛选</el-button>
            <el-button @click="openOwnRecords">我的借用记录</el-button
            ><el-button :loading="consumableLoading" @click="loadConsumables"
              >刷新库存</el-button
            ><span class="help-text" aria-live="polite">共 {{ consumableLoading || consumableError ? '—' : filteredConsumables.length }} 种</span>
          </div>
          <el-alert
            title="耗材借用说明"
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom: 16px"
          >
            <template #default>
              <div>
                借用后可在“我的借用记录”查看和归还。库存偏低与缺货分别标记，数量未知时请联系管理员核对。
              </div>
            </template>
          </el-alert>
          <el-alert
            v-if="consumableError"
            :title="consumableError"
            type="error"
            :closable="false"
          />
          <div v-if="!consumableError" class="task-cards mobile-list" v-loading="consumableLoading">
            <article
              v-for="row in pagedConsumables"
              :key="row.id"
              class="task-card"
            >
              <h3>{{ row.name }} <el-tag :type="consumableStockType(consumableStockState(row))">{{ consumableStockLabel(consumableStockState(row)) }}</el-tag></h3>
              <p>{{ row.itemCode }} · {{ row.location }}</p>
              <p>可用 {{ row.availableQuantity ?? '—' }} {{ row.unit }}</p>
              <div class="card-actions">
                <el-button
                  type="primary"
                  :disabled="!canBorrowConsumables || !['stocked', 'low'].includes(consumableStockState(row))"
                  @click="openBorrowDialog(row)"
                  >借用</el-button
                ><el-button
                  v-if="canManageConsumables"
                  @click="openConsumableRecords(row)"
                  >记录</el-button
                ><el-button
                  v-if="canManageConsumables"
                  @click="handleEditConsumable(row)"
                  >编辑</el-button
                >
              </div>
            </article>
            <el-empty v-if="!consumableLoading && !pagedConsumables.length" description="没有符合条件的耗材，可调整或清空筛选" />
          </div>
          <el-table
            v-if="!consumableError"
            class="desktop-list"
            :data="pagedConsumables"
            border
            stripe
            v-loading="consumableLoading"
            style="width: 100%"
            empty-text="没有符合条件的耗材，可调整或清空筛选"
          >
            <el-table-column prop="itemCode" label="耗材编码" min-width="140" />
            <el-table-column prop="name" label="名称" min-width="120" />
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="model" label="型号" width="120" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column label="库存" min-width="210">
              <template #default="{ row }">
                <span>总数：{{ row.totalQuantity ?? '—' }}</span>
                <el-tag
                  :type="
                    consumableStockType(consumableStockState(row))
                  "
                  style="margin-left: 8px"
                >
                  {{ consumableStockLabel(consumableStockState(row)) }} · {{ row.availableQuantity ?? '—' }} {{ row.unit }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="location" label="存放位置" width="150" />
            <el-table-column prop="warningStock" label="预警值" width="100" />
            <el-table-column label="操作" :width="canManageConsumables ? 260 : 100" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  @click="openBorrowDialog(row)"
                  :disabled="
                    !['stocked', 'low'].includes(consumableStockState(row)) || !canBorrowConsumables
                  "
                >
                  借用
                </el-button>
                <el-button
                  size="small"
                  @click="openConsumableRecords(row)"
                  v-if="canViewConsumableRecords"
                >
                  借用记录
                </el-button>
                <template v-if="canManageConsumables">
                  <el-button size="small" @click="handleEditConsumable(row)"
                    >编辑</el-button
                  >
                  <el-button
                    size="small"
                    type="danger"
                    @click="handleDeleteConsumable(row)"
                    >删除</el-button
                  >
                </template>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="!consumableError" class="pagination-row">
            <el-pagination v-model:current-page="equipmentFilters.stockPage" :total="filteredConsumables.length" :page-size="20" layout="total, prev, pager, next" />
          </div>
        </el-tab-pane>

        <el-tab-pane
          label="管理员设备绑定"
          name="manager-binding"
          v-if="isSystemAdmin"
        >
          <div style="margin-bottom: 20px">
            <el-alert
              title="设备管理员绑定设置"
              type="info"
              :closable="false"
              show-icon
            >
              <template #default>
                <div>
                  为预约设备管理员分配可管理的设备。一个管理员可以管理多台设备，一台设备也可以被多个管理员管理。
                </div>
              </template>
            </el-alert>
          </div>

          <el-row :gutter="20" style="margin-bottom: 20px">
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #409eff"
                  >
                    {{ reservationManagers.length }}
                  </div>
                  <div style="color: #999; margin-top: 5px">管理员总数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #67c23a"
                  >
                    {{ equipmentList.length }}
                  </div>
                  <div style="color: #999; margin-top: 5px">设备总数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #e6a23c"
                  >
                    {{ totalEquipmentBindings }}
                  </div>
                  <div style="color: #999; margin-top: 5px">绑定关系数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #f56c6c"
                  >
                    {{ equipmentWithManagers }}
                  </div>
                  <div style="color: #999; margin-top: 5px">已分配设备数</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div
            style="
              margin-bottom: 20px;
              display: flex;
              justify-content: space-between;
              align-items: center;
              flex-wrap: wrap;
              gap: 10px;
            "
          >
            <el-radio-group v-model="bindingViewMode">
              <el-radio-button label="manager">按管理员查看</el-radio-button>
              <el-radio-button label="equipment">按设备查看</el-radio-button>
            </el-radio-group>
            <el-input
              v-model="bindingSearchKeyword"
              placeholder="搜索管理员或设备"
              style="width: 100%; max-width: 300px"
              clearable
              @clear="handleBindingSearch"
              @keyup.enter="handleBindingSearch"
            >
              <template #append>
                <el-button icon="Search" @click="handleBindingSearch" />
              </template>
            </el-input>
          </div>

          <el-table
            v-if="bindingViewMode === 'manager'"
            :data="filteredManagers"
            border
            stripe
            v-loading="managersLoading"
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column prop="fullName" label="姓名" min-width="120" />
            <el-table-column label="部门" min-width="150">
              <template #default="{ row }">
                <template
                  v-if="
                    row.departments &&
                    Array.isArray(row.departments) &&
                    row.departments.length > 0
                  "
                >
                  <el-tag
                    v-for="dept in row.departments"
                    :key="dept.id || dept"
                    size="small"
                    style="margin-right: 4px; margin-bottom: 4px"
                  >
                    {{ getDepartmentName(dept) }}
                  </el-tag>
                </template>
                <template v-else>
                  {{ getDepartmentName(row.department) }}
                </template>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="联系方式" width="140" />
            <el-table-column label="已管理设备数" width="140" align="center">
              <template #default="{ row }">
                <el-tag type="primary">{{
                  getManagedEquipment(row).length
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="已管理设备" min-width="320">
              <template #default="{ row }">
                <el-tag
                  v-for="equipment in getManagedEquipment(row)"
                  :key="equipment.id"
                  style="margin-right: 8px; margin-bottom: 4px"
                >
                  {{ equipment.equipmentName }} ({{ equipment.equipmentCode }})
                </el-tag>
                <span
                  v-if="getManagedEquipment(row).length === 0"
                  style="color: #999"
                  >暂无</span
                >
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  @click="handleEditManagerEquipment(row)"
                  >设置设备</el-button
                >
                <el-button
                  size="small"
                  type="danger"
                  @click="handleClearManagerEquipment(row)"
                  v-if="getManagedEquipment(row).length > 0"
                >
                  清空
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-table
            v-else
            :data="filteredEquipmentForBinding"
            border
            stripe
            v-loading="equipmentLoading"
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column
              prop="equipmentCode"
              label="设备编号"
              min-width="120"
            />
            <el-table-column
              prop="equipmentName"
              label="设备名称"
              min-width="160"
            />
            <el-table-column prop="category" label="类别" min-width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="管理员数量" width="120" align="center">
              <template #default="{ row }">
                <el-tag type="success">{{
                  getEquipmentManagers(row).length
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="负责管理员" min-width="320">
              <template #default="{ row }">
                <el-tag
                  v-for="manager in getEquipmentManagers(row)"
                  :key="manager.id"
                  style="margin-right: 8px; margin-bottom: 4px"
                >
                  {{ manager.fullName || manager.username }} ({{
                    manager.username
                  }})
                </el-tag>
                <span
                  v-if="getEquipmentManagers(row).length === 0"
                  style="color: #999"
                  >暂无</span
                >
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  @click="handleEditEquipmentManagers(row)"
                  >设置管理员</el-button
                >
                <el-button
                  size="small"
                  type="danger"
                  @click="handleClearEquipmentManagers(row)"
                  v-if="getEquipmentManagers(row).length > 0"
                >
                  清空
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 管理员设备绑定对话框（从管理员角度） -->
    <ManagementDialog
      v-model="managerBindingDialogVisible"
      title="设置管理员设备"
      :busy="actionSaving"
      :error="managementError"
      :summary="selectedManager?.fullName || selectedManager?.username"
      :summary-detail="`已选 ${selectedEquipmentIds.length} 台设备`"
      description="搜索并勾选关联对象，检查新增和移除数量后保存。"
      submit-label="保存设置"
      @submit="handleSaveManagerEquipment"
    >
      <template #default="{ step }">
        <ResourcePicker
          v-model="selectedEquipmentIds"
          :options="
            equipmentList.map((e) => ({
              id: e.id,
              label: `${e.equipmentName} (${e.equipmentCode})`
            }))
          "
        />
      </template>
    </ManagementDialog>

    <!-- 设备管理员绑定对话框（从设备角度） -->
    <ManagementDialog
      v-model="equipmentManagerBindingDialogVisible"
      title="设置设备管理员"
      :busy="actionSaving"
      :error="managementError"
      :summary="selectedEquipmentForBinding?.equipmentName"
      :summary-detail="`已选 ${selectedManagerIds.length} 位管理员`"
      description="搜索并勾选关联对象，检查新增和移除数量后保存。"
      submit-label="保存设置"
      @submit="handleSaveEquipmentManagers"
    >
      <template #default="{ step }">
        <ResourcePicker
          v-model="selectedManagerIds"
          :options="
            reservationManagers.map((u) => ({
              id: u.id,
              label: `${u.fullName || u.username} (${u.username})`
            }))
          "
        />
      </template>
    </ManagementDialog>

    <!-- 添加/编辑设备对话框 -->
    <ManagementDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑设备' : '添加设备'"
      :steps="equipmentSteps"
      :validate-step="validateEquipmentStep"
      :busy="actionSaving"
      :error="managementError"
      :summary="form.equipmentName || '未命名设备'"
      :summary-detail="`${form.equipmentCode || '待填写编号'} · ${getStatusText(form.status)}`"
      submit-label="保存设备"
      @submit="handleSave"
    >
      <template #default="{ step }">
        <el-form :model="form" label-position="top" @submit.prevent>
          <section class="management-grid" v-show="step === 0">
            <el-form-item label="设备编号" required>
              <el-input
                v-model="form.equipmentCode"
                placeholder="例如 EQ-001"
              />
            </el-form-item>
            <el-form-item label="设备名称" required>
              <el-input
                v-model="form.equipmentName"
                placeholder="例如 数字示波器"
              />
            </el-form-item>
            <el-form-item label="类别（选填）">
              <el-input v-model="form.category" placeholder="例如 测量仪器" />
            </el-form-item>
            <el-form-item label="位置（选填）">
              <el-input
                v-model="form.location"
                placeholder="设备所在房间或区域"
              />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="form.status">
                <el-option label="可用" value="AVAILABLE" />
                <el-option label="使用中" value="IN_USE" />
                <el-option label="维护中" value="MAINTENANCE" />
                <el-option label="损坏" value="DAMAGED" />
                <el-option label="已报废" value="RETIRED" />
              </el-select>
            </el-form-item>
          </section>
          <section class="management-grid" v-show="step === 1">
            <el-form-item label="型号（选填）">
              <el-input v-model="form.model" placeholder="设备型号" />
            </el-form-item>
            <el-form-item label="厂商（选填）">
              <el-input v-model="form.manufacturer" placeholder="生产厂商" />
            </el-form-item>
            <el-form-item label="购买日期（选填）">
              <el-date-picker
                v-model="form.purchaseDate"
                type="date"
                placeholder="选择购买日期"
                popper-class="management-date-picker"
              />
            </el-form-item>
            <el-form-item label="规格参数（选填）" class="management-wide">
              <el-input
                v-model="form.specifications"
                placeholder="尺寸、性能或技术参数"
                type="textarea"
                :rows="3"
              />
            </el-form-item>
            <el-form-item label="描述（选填）" class="management-wide">
              <el-input
                v-model="form.description"
                placeholder="使用说明或其他备注"
                type="textarea"
                :rows="3"
              />
            </el-form-item>
          </section>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 设备详情对话框 -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="设备详情"
      width="90%"
      style="max-width: 600px"
    >
      <el-descriptions :column="1" border direction="vertical">
        <el-descriptions-item label="设备编号">{{
          selectedEquipment.equipmentCode
        }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{
          selectedEquipment.equipmentName
        }}</el-descriptions-item>
        <el-descriptions-item label="类别">{{
          selectedEquipment.category
        }}</el-descriptions-item>
        <el-descriptions-item label="型号">{{
          selectedEquipment.model
        }}</el-descriptions-item>
        <el-descriptions-item label="厂商">{{
          selectedEquipment.manufacturer
        }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{
          selectedEquipment.location
        }}</el-descriptions-item>
        <el-descriptions-item label="购买日期">
          {{ formatDate(selectedEquipment.purchaseDate) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedEquipment.status)">
            {{ getStatusText(selectedEquipment.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="规格参数">
          {{ selectedEquipment.specifications || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="描述">
          {{ selectedEquipment.description || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(selectedEquipment.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDateTime(selectedEquipment.updatedAt) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 添加/编辑耗材对话框 -->
    <ManagementDialog
      v-model="consumableDialogVisible"
      :title="consumableForm.id ? '编辑耗材' : '添加耗材'"
      :steps="consumableSteps"
      :validate-step="validateConsumableStep"
      :busy="actionSaving"
      :error="managementError"
      :summary="consumableForm.name || '未命名耗材'"
      :summary-detail="`${consumableForm.itemCode || '待填写编码'} · 可用 ${consumableForm.availableQuantity ?? '—'} / 总库存 ${consumableForm.totalQuantity ?? '—'} ${consumableForm.unit || ''}`"
      submit-label="保存耗材"
      @submit="handleSaveConsumable"
    >
      <template #default="{ step }">
        <el-form :model="consumableForm" label-position="top" @submit.prevent>
          <section class="management-grid" v-show="step === 0">
            <el-form-item label="耗材编码" required>
              <el-input
                v-model="consumableForm.itemCode"
                placeholder="例如 C-001"
              />
            </el-form-item>
            <el-form-item label="名称" required>
              <el-input
                v-model="consumableForm.name"
                placeholder="例如 杜邦线"
              />
            </el-form-item>
            <el-form-item label="分类（选填）">
              <el-input
                v-model="consumableForm.category"
                placeholder="耗材分类"
              />
            </el-form-item>
            <el-form-item label="单位（选填）">
              <el-input
                v-model="consumableForm.unit"
                placeholder="例如 个、盒、卷"
              />
            </el-form-item>
            <el-form-item label="库存类型" required>
              <el-select v-model="consumableForm.inventoryMode" style="width: 100%">
                <el-option label="消耗品（领用后不归还）" value="CONSUMABLE" />
                <el-option label="周转物品（借出后归还）" value="RETURNABLE" />
              </el-select>
            </el-form-item>
            <el-form-item label="存放位置（选填）" class="management-wide">
              <el-input
                v-model="consumableForm.location"
                placeholder="库位或所在房间"
              />
            </el-form-item>
          </section>
          <section class="management-grid" v-show="step === 1">
            <el-form-item label="总库存" required>
              <el-input-number
                v-model="consumableForm.totalQuantity"
                :min="0"
                :precision="0"
              />
            </el-form-item>
            <el-form-item label="可用数" required>
              <el-input-number
                v-model="consumableForm.availableQuantity"
                :min="0"
                :precision="0"
              />
            </el-form-item>
            <el-form-item label="预警值" required>
              <el-input-number
                v-model="consumableForm.warningStock"
                :min="0"
                :precision="0"
              />
            </el-form-item>
            <el-form-item label="型号（选填）">
              <el-input v-model="consumableForm.model" placeholder="耗材型号" />
            </el-form-item>
            <p class="management-help management-wide">
              可用数应不超过总库存；可用数低于或等于预警值时将提示库存关注。
            </p>
            <el-form-item label="规格（选填）" class="management-wide">
              <el-input
                v-model="consumableForm.specifications"
                placeholder="尺寸、规格或包装说明"
                type="textarea"
                :rows="3"
              />
            </el-form-item>
            <el-form-item label="描述（选填）" class="management-wide">
              <el-input
                v-model="consumableForm.description"
                placeholder="其他补充说明"
                type="textarea"
                :rows="3"
              />
            </el-form-item>
          </section>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 耗材借用对话框 -->
    <ManagementDialog
      v-model="borrowDialogVisible"
      title="借用耗材"
      :busy="borrowSubmitting"
      :error="managementError"
      :validate-step="validateBorrow"
      :summary="selectedConsumable?.name"
      :summary-detail="`当前可用 ${selectedConsumable?.availableQuantity ?? '—'} ${selectedConsumable?.unit || ''}`"
      description="选择借用人和数量，核对库存后提交。"
      submit-label="确认借用"
      width="640px"
      @submit="submitBorrow"
    >
      <template #default="{ step }">
        <el-form :model="borrowForm" label-width="120px" label-position="top">
          <el-form-item label="借用方式">
            <el-radio-group v-model="borrowForm.targetType">
              <el-radio label="self">本人</el-radio>
              <el-radio label="user" v-if="canManageConsumables"
                >指定用户</el-radio
              >
              <el-radio label="department" v-if="canManageConsumables"
                >部门</el-radio
              >
            </el-radio-group>
          </el-form-item>
          <el-form-item
            label="选择用户"
            required
            v-if="borrowForm.targetType === 'user' && canManageConsumables"
          >
            <el-select
              v-model="borrowForm.userId"
              placeholder="选择用户"
              filterable
              style="width: 100%"
            >
              <el-option
                v-for="user in allUsers"
                :key="user.id"
                :label="`${user.fullName || user.username}`"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            label="选择部门"
            required
            v-if="
              borrowForm.targetType === 'department' && canManageConsumables
            "
          >
            <el-select
              v-model="borrowForm.departmentId"
              placeholder="选择部门"
              filterable
              style="width: 100%"
            >
              <el-option
                v-for="dept in departments"
                :key="dept.id"
                :label="dept.deptName"
                :value="dept.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="借用数量" required>
            <el-input-number
              v-model="borrowForm.quantity"
              :min="1"
              :max="selectedConsumable.availableQuantity || 1"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="用途说明（选填）">
            <el-input
              v-model="borrowForm.purpose"
              type="textarea"
              :rows="3"
              placeholder="请输入用途"
            />
          </el-form-item>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 耗材借用记录抽屉 -->
    <el-drawer
      v-model="recordsDrawerVisible"
      :title="
        ownRecordsMode
          ? '我的耗材借用记录'
          : `耗材借用记录 - ${selectedConsumable?.name || ''}`
      "
      size="80%"
    >
      <el-alert
        v-if="recordsError"
        :title="recordsError"
        type="error"
        :closable="false"
      />
      <el-table :data="consumableRecords" v-loading="recordsLoading" border>
        <el-table-column prop="consumable.name" label="耗材" min-width="120" />
        <el-table-column prop="user.fullName" label="用户" width="140">
          <template #default="{ row }">
            {{ row.user?.fullName || row.user?.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="department.deptName" label="部门" width="140">
          <template #default="{ row }">
            {{ row.department?.deptName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="90" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'BORROWED' || row.status === 'PARTIAL_RETURN' ? 'warning' : 'success'">
              {{ row.status === 'BORROWED' ? '借用中' : row.status === 'PARTIAL_RETURN' ? `部分归还（未还 ${row.quantity - (row.returnedQuantity || 0)}）` : row.status === 'CONSUMED' ? '已领用' : '已归还' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" />
        <el-table-column prop="startTime" label="借出时间" width="160">
          <template #default="{ row }">{{
            formatDateTime(row.startTime)
          }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="归还时间" width="160">
          <template #default="{ row }">{{
            row.endTime ? formatDateTime(row.endTime) : '-'
          }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="success"
              v-if="
                (row.status === 'BORROWED' || row.status === 'PARTIAL_RETURN') &&
                (canManageConsumables ||
                  row.user?.id === authStore.state.user?.id)
              "
              :loading="returningIds.includes(row.id)"
              @click="handleReturnConsumable(row)"
            >
              归还
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import ManagementDialog from '@/components/ManagementDialog.vue'
const managementError = ref('')
import {
  ElAlert,
  ElButton,
  ElCard,
  ElCol,
  ElDatePicker,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElDrawer,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElInputNumber,
  ElOption,
  ElPagination,
  ElRadio,
  ElRadioButton,
  ElRadioGroup,
  ElRow,
  ElSelect,
  ElTabPane,
  ElTable,
  ElTableColumn,
  ElTabs,
  ElTag
} from 'element-plus'
import { formatDateTime } from '@/utils/ux'
import { useSingleFlight } from '@/composables/useSingleFlight'
const { busy: actionSaving, guard: guardAction } = useSingleFlight()
import { notifyError } from '@/utils/ux'
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue'
import { createLatestRequest } from '@/utils/directory'
import { useRouter } from 'vue-router'
import { useRouteFilters } from '@/composables/useRouteFilters'
import { usePagedList } from '@/composables/usePagedList'
import { consumableStockState, consumableStockLabel, consumableStockType } from '@/utils/resourceOverview'
import { errorText } from '@/utils/ux'
import { getRepairTickets, updateRepairTicket } from '@/api/equipmentRepairs'
import ResourcePicker from '@/components/ResourcePicker.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getEquipment,
  createEquipment,
  updateEquipment,
  deleteEquipment,
  searchEquipment
} from '@/api/equipment'
import {
  getConsumables,
  createConsumable,
  updateConsumable,
  deleteConsumable,
  borrowConsumable,
  returnConsumable,
  getConsumableRecords,
  getOwnConsumableRecords
} from '@/api/consumables'
import { getUsers, assignManagedEquipment } from '@/api/users'
import { getDepartments } from '@/api/departments'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const equipmentList = ref([])
const reservationManagers = ref([])
const dialogVisible = ref(false)
const detailsDialogVisible = ref(false)
const managerBindingDialogVisible = ref(false)
const equipmentManagerBindingDialogVisible = ref(false)
const equipmentFilters = useRouteFilters({
  keyword: '',
  state:
    authStore.state.user?.role === 'RESERVATION_USER' ? 'AVAILABLE' : 'all',
  category: '',
  page: 1,
  tab: 'equipment',
  stock: 'all',
  stockKeyword: '',
  stockPage: 1
}, {
  pageResets: { page: ['keyword', 'state', 'category'], stockPage: ['stock', 'stockKeyword'] }
})
const searchKeyword = computed({
  get: () => equipmentFilters.keyword,
  set: (value) => {
    equipmentFilters.keyword = value
  }
})
const bindingSearchKeyword = ref('')
const selectedEquipment = ref({})
const selectedManager = ref(null)
const selectedEquipmentForBinding = ref(null)
const selectedEquipmentIds = ref([])
const selectedManagerIds = ref([])
const activeTab = computed({
  get: () => equipmentFilters.tab,
  set: (value) => {
    equipmentFilters.tab = value
  }
})
const bindingViewMode = ref('manager')
const managersLoading = ref(false)
const equipmentLoading = ref(false)
const equipmentError = ref('')
const consumableError = ref('')
const recordsError = ref('')
const repairTickets = ref([])
const repairLoading = ref(false)
const repairError = ref('')
const repairStatus = ref('')
const ownRecordsMode = ref(false)
const returningIds = ref([])
const consumableList = ref([])
const consumableLoading = ref(false)
const consumableSearchKeyword = computed({
  get: () => equipmentFilters.stockKeyword,
  set: value => { equipmentFilters.stockKeyword = value }
})
const consumableDialogVisible = ref(false)
const selectedConsumable = ref(null)
const borrowDialogVisible = ref(false)
const borrowSubmitting = ref(false)
const consumableRecords = ref([])
const recordsDrawerVisible = ref(false)
const recordsLoading = ref(false)
const departments = ref([])
const allUsers = ref([])

const userRole = computed(() => authStore.state.user?.role)
const isSystemAdmin = computed(() => userRole.value === 'SYSTEM_ADMIN')
const isReservationManager = computed(
  () => userRole.value === 'RESERVATION_MANAGER'
)
const isReservationUser = computed(() => userRole.value === 'RESERVATION_USER')
const canManageConsumables = computed(
  () => isSystemAdmin.value || isReservationManager.value
)
const canBorrowConsumables = computed(() =>
  ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'].includes(
    userRole.value
  )
)
const canViewConsumableRecords = computed(
  () => isSystemAdmin.value || isReservationManager.value
)
const currentTabTitle = computed(() => {
  if (activeTab.value === 'equipment') {
    return isReservationUser.value ? '设备使用' : '设备管理'
  }
  if (activeTab.value === 'consumables') {
    return canManageConsumables.value ? '耗材管理' : '耗材借用'
  }
  if (activeTab.value === 'manager-binding') {
    return '设备管理员绑定'
  }
  if (activeTab.value === 'repairs') return '维修工单'
  return '设备管理'
})

// 预约使用用户只能看到可用设备
const form = ref({
  id: null,
  equipmentCode: '',
  equipmentName: '',
  category: '',
  model: '',
  specifications: '',
  manufacturer: '',
  purchaseDate: null,
  location: '',
  status: 'AVAILABLE',
  description: ''
})

const createEmptyConsumableForm = () => ({
  id: null,
  itemCode: '',
  name: '',
  category: '',
  model: '',
  specifications: '',
  unit: '',
  totalQuantity: 0,
  availableQuantity: 0,
  warningStock: 0,
  inventoryMode: 'RETURNABLE',
  location: '',
  description: ''
})

const consumableForm = ref(createEmptyConsumableForm())

const createDefaultBorrowForm = () => ({
  targetType: 'self',
  userId: null,
  departmentId: null,
  quantity: 1,
  purpose: ''
})

const borrowForm = ref(createDefaultBorrowForm())

const normalizeEquipment = (equipment) => {
  if (!equipment) return {}
  const normalizeDepartment = (dept) => {
    if (!dept) return ''
    if (typeof dept === 'string') return dept
    return dept.deptName || dept.name || dept.code || ''
  }
  return {
    id: equipment.id,
    equipmentCode: equipment.equipmentCode,
    equipmentName: equipment.equipmentName,
    category: equipment.category,
    model: equipment.model,
    specifications: equipment.specifications,
    manufacturer: equipment.manufacturer,
    purchaseDate: equipment.purchaseDate,
    location: equipment.location,
    status: equipment.status,
    description: equipment.description,
    createdAt: equipment.createdAt,
    updatedAt: equipment.updatedAt,
    managers: (equipment.managers || []).map((manager) => ({
      id: manager.id,
      username: manager.username,
      fullName: manager.fullName || '',
      departments:
        manager.departments && Array.isArray(manager.departments)
          ? manager.departments
          : manager.department
            ? [manager.department]
            : [],
      department: normalizeDepartment(manager.department), // 保留用于兼容
      phone: manager.phone || ''
    }))
  }
}

const normalizeConsumable = (consumable) => {
  if (!consumable) return {}
  return {
    id: consumable.id,
    itemCode: consumable.itemCode,
    name: consumable.name,
    category: consumable.category,
    model: consumable.model,
    specifications: consumable.specifications,
    unit: consumable.unit,
    totalQuantity: consumable.totalQuantity,
    availableQuantity: consumable.availableQuantity,
    warningStock: consumable.warningStock ?? 0,
    location: consumable.location,
    description: consumable.description,
    createdAt: consumable.createdAt,
    updatedAt: consumable.updatedAt
  }
}

const getManagedEquipment = (manager) => {
  if (!manager || !manager.id) return []

  if (
    manager.managedEquipment &&
    Array.isArray(manager.managedEquipment) &&
    manager.managedEquipment.length > 0
  ) {
    return manager.managedEquipment
  }

  const equipments = []
  equipmentList.value.forEach((equipment) => {
    if (equipment.managers && Array.isArray(equipment.managers)) {
      if (equipment.managers.some((m) => m.id === manager.id)) {
        equipments.push({
          id: equipment.id,
          equipmentCode: equipment.equipmentCode,
          equipmentName: equipment.equipmentName,
          status: equipment.status
        })
      }
    }
  })
  return equipments
}

const getEquipmentManagers = (equipment) => {
  if (!equipment || !equipment.id) return []

  if (
    equipment.managers &&
    Array.isArray(equipment.managers) &&
    equipment.managers.length > 0
  ) {
    // 清理数据，确保包含多个部门信息
    return equipment.managers.map((manager) => ({
      id: manager.id,
      username: manager.username,
      fullName: manager.fullName || '',
      departments:
        manager.departments && Array.isArray(manager.departments)
          ? manager.departments
          : manager.department
            ? [manager.department]
            : [],
      department: manager.department, // 保留用于兼容
      phone: manager.phone || ''
    }))
  }

  const managers = []
  reservationManagers.value.forEach((manager) => {
    const managedEquipments = getManagedEquipment(manager)
    if (managedEquipments.some((e) => e.id === equipment.id)) {
      managers.push({
        id: manager.id,
        username: manager.username,
        fullName: manager.fullName || '',
        departments:
          manager.departments ||
          (manager.department ? [manager.department] : []),
        department: manager.department, // 保留用于兼容
        phone: manager.phone || ''
      })
    }
  })
  return managers
}

const filteredEquipmentList = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  return equipmentList.value.filter(
    (eq) =>
      (equipmentFilters.state === 'all' ||
        eq.status === equipmentFilters.state) &&
      (!equipmentFilters.category ||
        (eq.category?.trim() || '未分类') === equipmentFilters.category) &&
      (!keyword ||
        [eq.equipmentName, eq.equipmentCode].some((value) =>
          value?.toLowerCase().includes(keyword)
        ))
  )
})
const equipmentCategories = computed(() => [
  ...new Set(equipmentList.value.map((e) => e.category?.trim() || '未分类'))
])
const pagedEquipment = usePagedList(filteredEquipmentList, equipmentFilters, equipmentLoading)
const resetEquipmentFilters = () => Object.assign(equipmentFilters, { state: 'all', keyword: '', category: '', page: 1 })

const filteredConsumables = computed(() => {
  const keyword = consumableSearchKeyword.value.trim().toLowerCase()
  return consumableList.value.filter((item) => {
    const state = consumableStockState(item)
    const stockMatches = equipmentFilters.stock === 'all' || (equipmentFilters.stock === 'available' ? ['stocked', 'low'].includes(state) : state === equipmentFilters.stock)
    return stockMatches && (!keyword ||
      item.name?.toLowerCase().includes(keyword) ||
      item.itemCode?.toLowerCase().includes(keyword) ||
      item.category?.toLowerCase().includes(keyword)
    )
  })
})
const pagedConsumables = usePagedList(filteredConsumables, equipmentFilters, consumableLoading, 'stockPage')
const resetConsumableFilters = () => Object.assign(equipmentFilters, { stock: 'all', stockKeyword: '', stockPage: 1 })

const filteredManagers = computed(() => {
  if (!bindingSearchKeyword.value) {
    return reservationManagers.value
  }
  const keyword = bindingSearchKeyword.value.toLowerCase()
  return reservationManagers.value.filter((manager) => {
    // 处理多个部门
    const deptNames =
      manager.departments && manager.departments.length > 0
        ? manager.departments.map((dept) =>
            getDepartmentName(dept).toLowerCase()
          )
        : [getDepartmentName(manager.department).toLowerCase()]
    const matchesDept = deptNames.some((name) => name.includes(keyword))

    return (
      manager.username?.toLowerCase().includes(keyword) ||
      manager.fullName?.toLowerCase().includes(keyword) ||
      matchesDept ||
      getManagedEquipment(manager).some(
        (equipment) =>
          equipment.equipmentName?.toLowerCase().includes(keyword) ||
          equipment.equipmentCode?.toLowerCase().includes(keyword)
      )
    )
  })
})

const filteredEquipmentForBinding = computed(() => {
  if (!bindingSearchKeyword.value) {
    return equipmentList.value
  }
  const keyword = bindingSearchKeyword.value.toLowerCase()
  return equipmentList.value.filter((equipment) => {
    const managers = getEquipmentManagers(equipment)
    return (
      equipment.equipmentName?.toLowerCase().includes(keyword) ||
      equipment.equipmentCode?.toLowerCase().includes(keyword) ||
      equipment.category?.toLowerCase().includes(keyword) ||
      managers.some(
        (manager) =>
          manager.username?.toLowerCase().includes(keyword) ||
          manager.fullName?.toLowerCase().includes(keyword)
      )
    )
  })
})

const totalEquipmentBindings = computed(() => {
  let count = 0
  reservationManagers.value.forEach((manager) => {
    count += getManagedEquipment(manager).length
  })
  return count
})

const equipmentWithManagers = computed(() => {
  return equipmentList.value.filter(
    (equipment) => getEquipmentManagers(equipment).length > 0
  ).length
})

const equipmentRequests = createLatestRequest()
const stockRequests = createLatestRequest()
onBeforeUnmount(() => { equipmentRequests.invalidate(); stockRequests.invalidate() })
const loadEquipment = async () => {
  const token = equipmentRequests.next()
  equipmentError.value = ''
  try {
    equipmentLoading.value = true
    const res = await getEquipment({ silent: true })
    if (!equipmentRequests.current(token)) return
    equipmentList.value = (res.data || []).map((item) =>
      normalizeEquipment(item)
    )
  } catch (error) {
    if (equipmentRequests.current(token)) equipmentError.value = errorText(error, '加载设备列表失败')
  } finally {
    if (equipmentRequests.current(token)) equipmentLoading.value = false
  }
}

const loadConsumables = async () => {
  const token = stockRequests.next()
  consumableError.value = ''
  try {
    consumableLoading.value = true
    const res = await getConsumables({ silent: true })
    if (!stockRequests.current(token)) return
    consumableList.value = (res.data || []).map((item) =>
      normalizeConsumable(item)
    )
  } catch (error) {
    if (stockRequests.current(token)) consumableError.value = errorText(error, '加载耗材列表失败')
  } finally {
    if (stockRequests.current(token)) consumableLoading.value = false
  }
}

const handleConsumableSearch = () => {
  equipmentFilters.stockPage = 1
}

const showConsumableDialog = () => {
  consumableForm.value = createEmptyConsumableForm()
  consumableDialogVisible.value = true
}

const handleEditConsumable = (row) => {
  consumableForm.value = { ...row }
  consumableDialogVisible.value = true
}

const handleSaveConsumable = guardAction(async () => {
  managementError.value = ''
  try {
    const payload = { ...consumableForm.value }
    if (!payload.itemCode || !payload.name) {
      ElMessage.warning('请填写完整的耗材信息')
      return
    }
    if (payload.availableQuantity > payload.totalQuantity) {
      payload.availableQuantity = payload.totalQuantity
    }
    if (payload.availableQuantity < 0) payload.availableQuantity = 0
    if (payload.warningStock < 0) payload.warningStock = 0

    if (payload.id) {
      await updateConsumable(payload.id, payload)
      ElMessage.success('耗材更新成功')
    } else {
      await createConsumable(payload)
      ElMessage.success('耗材创建成功')
    }
    consumableDialogVisible.value = false
    await loadConsumables()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(
      error,
      '保存失败：' +
        (error.response?.data?.message || error.message || '未知错误')
    )
  }
})

const handleDeleteConsumable = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除耗材「${row.name}」吗？`, '提示', {
      type: 'warning'
    })
    await deleteConsumable(row.id)
    ElMessage.success('删除成功')
    await loadConsumables()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const openBorrowDialog = (row) => {
  selectedConsumable.value = row
  borrowForm.value = createDefaultBorrowForm()
  borrowForm.value.quantity = row.availableQuantity > 0 ? 1 : 0
  borrowDialogVisible.value = true
}

const resolveBorrowUserId = () => {
  if (borrowForm.value.targetType === 'self') {
    return authStore.state.user?.id || null
  }
  if (borrowForm.value.targetType === 'user') {
    return borrowForm.value.userId
  }
  return null
}

const resolveBorrowDepartmentId = () => {
  if (borrowForm.value.targetType === 'department') {
    return borrowForm.value.departmentId
  }
  return null
}

const submitBorrow = async () => {
  managementError.value = ''
  if (borrowSubmitting.value) return
  if (!selectedConsumable.value) return
  if (borrowForm.value.quantity <= 0) {
    ElMessage.warning('请输入正确的借用数量')
    return
  }
  if (
    (selectedConsumable.value.availableQuantity || 0) <
    borrowForm.value.quantity
  ) {
    ElMessage.warning('可用库存不足')
    return
  }

  const userId = resolveBorrowUserId()
  const departmentId = resolveBorrowDepartmentId()

  if (!userId && !departmentId) {
    ElMessage.warning('请指定借用人或部门')
    return
  }

  try {
    borrowSubmitting.value = true
    await borrowConsumable(selectedConsumable.value.id, {
      userId,
      departmentId,
      quantity: borrowForm.value.quantity,
      purpose: borrowForm.value.purpose
    })
    ElMessage.success('借用成功')
    borrowDialogVisible.value = false
    await loadConsumables()
    if (recordsDrawerVisible.value && selectedConsumable.value?.id) {
      await loadConsumableRecords(selectedConsumable.value.id)
    }
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, error.response?.data?.message || '借用失败')
  } finally {
    borrowSubmitting.value = false
  }
}

const openConsumableRecords = async (row) => {
  ownRecordsMode.value = false
  selectedConsumable.value = row
  recordsDrawerVisible.value = true
  await loadConsumableRecords(row.id)
}

const loadConsumableRecords = async (consumableId) => {
  recordsError.value = ''
  try {
    recordsLoading.value = true
    const res = await getConsumableRecords(consumableId)
    consumableRecords.value = res.data || []
  } catch (error) {
    recordsError.value = errorText(error, '加载借用记录失败')
  } finally {
    recordsLoading.value = false
  }
}

const openOwnRecords = async () => {
  ownRecordsMode.value = true
  recordsDrawerVisible.value = true
  recordsLoading.value = true
  recordsError.value = ''
  consumableRecords.value = []
  try {
    consumableRecords.value = (await getOwnConsumableRecords()).data || []
  } catch (error) {
    recordsError.value = errorText(error, '加载个人借用记录失败')
  } finally {
    recordsLoading.value = false
  }
}

const handleReturnConsumable = async (record) => {
  if (returningIds.value.includes(record.id)) return
  returningIds.value.push(record.id)
  try {
    const outstanding = Math.max(0, Number(record.quantity || 0) - Number(record.returnedQuantity || 0))
    let quantity = 0
    if (outstanding > 1) {
      const result = await ElMessageBox.prompt(`未归还 ${outstanding} ${record.consumable?.unit || ''}，请输入本次归还数量。`, '部分归还', { inputValue: String(outstanding), inputValidator: value => /^\d+$/.test(value) && Number(value) >= 1 && Number(value) <= outstanding ? true : `请输入 1-${outstanding} 的整数` })
      quantity = Number(result.value)
    }
    await returnConsumable(record.id, quantity)
    ElMessage.success(quantity > 0 && quantity < outstanding ? '已登记部分归还' : '归还成功')
    if (ownRecordsMode.value) await openOwnRecords()
    else if (selectedConsumable.value?.id) {
      await loadConsumableRecords(selectedConsumable.value.id)
    }
    await loadConsumables()
  } catch (error) {
    notifyError(error, '归还失败')
  } finally {
    returningIds.value = returningIds.value.filter((id) => id !== record.id)
  }
}

const handleSearch = () => {
  equipmentFilters.page = 1
}

const loadReservationManagers = async () => {
  if (!isSystemAdmin.value) return
  try {
    managersLoading.value = true
    const res = await getUsers()
    allUsers.value = res.data || []
    const managers = (res.data || []).filter(
      (user) => user.role === 'RESERVATION_MANAGER' && user.active
    )
    reservationManagers.value = managers.map((manager) => ({
      id: manager.id,
      username: manager.username,
      fullName: manager.fullName,
      // 支持多部门：优先使用departments数组，如果没有则使用department（兼容旧数据）
      departments:
        manager.departments && Array.isArray(manager.departments)
          ? manager.departments
          : manager.department
            ? [manager.department]
            : [],
      department: manager.department, // 保留用于兼容
      phone: manager.phone,
      email: manager.email,
      active: manager.active,
      role: manager.role,
      managedEquipment: (manager.managedEquipment || []).map((equipment) => ({
        id: equipment.id,
        equipmentCode: equipment.equipmentCode,
        equipmentName: equipment.equipmentName,
        status: equipment.status
      }))
    }))
  } catch (error) {
    notifyError(error, '加载管理员列表失败')
  } finally {
    managersLoading.value = false
  }
}

const loadDepartmentsData = async () => {
  if (!canManageConsumables.value) return
  try {
    const res = await getDepartments()
    departments.value = res.data || []
  } catch (error) {
    // 忽略提示，避免打扰
  }
}

const showAddDialog = () => {
  form.value = {
    id: null,
    equipmentCode: '',
    equipmentName: '',
    category: '',
    model: '',
    specifications: '',
    manufacturer: '',
    purchaseDate: null,
    location: '',
    status: 'AVAILABLE',
    description: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  if (form.value.purchaseDate) {
    form.value.purchaseDate = new Date(form.value.purchaseDate)
  }
  dialogVisible.value = true
}

const handleSave = guardAction(async () => {
  managementError.value = ''
  if (!form.value.equipmentCode.trim() || !form.value.equipmentName.trim()) {
    ElMessage.warning('请填写设备编号和设备名称')
    return
  }
  try {
    if (form.value.id) {
      await updateEquipment(form.value.id, form.value)
      ElMessage.success('设备更新成功')
    } else {
      await createEquipment(form.value)
      ElMessage.success('设备创建成功')
    }
    dialogVisible.value = false
    loadEquipment()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, '操作失败')
  }
})

const handleViewDetails = (row) => {
  selectedEquipment.value = row
  detailsDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此设备吗？', '提示', {
      type: 'warning'
    })
    await deleteEquipment(row.id)
    ElMessage.success('删除成功')
    loadEquipment()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const handleBindingSearch = () => {
  // computed 已处理筛选逻辑
}

const handleEditManagerEquipment = (manager) => {
  selectedManager.value = manager
  const managedEquipments = getManagedEquipment(manager)
  let equipmentIds = []
  if (managedEquipments && managedEquipments.length > 0) {
    equipmentIds = managedEquipments.map((eq) => eq.id)
  } else {
    equipmentIds = equipmentList.value
      .filter(
        (eq) => eq.managers && eq.managers.some((m) => m.id === manager.id)
      )
      .map((eq) => eq.id)
  }
  selectedEquipmentIds.value = equipmentIds
  managerBindingDialogVisible.value = true
}

const handleSaveManagerEquipment = guardAction(async () => {
  managementError.value = ''
  if (!selectedManager.value) return
  try {
    await assignManagedEquipment(
      selectedManager.value.id,
      selectedEquipmentIds.value
    )
    ElMessage.success('设备绑定设置成功')
    managerBindingDialogVisible.value = false
    await loadReservationManagers()
    await loadEquipment()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(
      error,
      '保存失败：' +
        (error.response?.data?.message || error.message || '未知错误')
    )
  }
})

const handleRemoveEquipmentFromManager = async (manager, equipment) => {
  try {
    const fullManager = reservationManagers.value.find(
      (m) => m.id === manager.id
    )
    if (!fullManager) return
    const currentEquipmentIds = getManagedEquipment(fullManager).map(
      (eq) => eq.id
    )
    const newEquipmentIds = currentEquipmentIds.filter(
      (id) => id !== equipment.id
    )
    await assignManagedEquipment(fullManager.id, newEquipmentIds)
    ElMessage.success('已移除设备')
    await loadReservationManagers()
    await loadEquipment()
  } catch (error) {
    notifyError(error, '操作失败')
  }
}

const handleClearManagerEquipment = async (manager) => {
  try {
    await ElMessageBox.confirm(
      `确定要清空管理员"${manager.fullName || manager.username}"的所有设备绑定吗？`,
      '提示',
      { type: 'warning' }
    )
    await assignManagedEquipment(manager.id, [])
    ElMessage.success('已清空所有设备绑定')
    await loadReservationManagers()
    await loadEquipment()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '操作失败')
    }
  }
}

const handleEditEquipmentManagers = (equipment) => {
  selectedEquipmentForBinding.value = {
    id: equipment.id,
    equipmentCode: equipment.equipmentCode,
    equipmentName: equipment.equipmentName,
    category: equipment.category,
    status: equipment.status
  }
  selectedManagerIds.value = getEquipmentManagers(equipment).map(
    (manager) => manager.id
  )
  equipmentManagerBindingDialogVisible.value = true
}

const handleSaveEquipmentManagers = guardAction(async () => {
  managementError.value = ''
  if (
    !selectedEquipmentForBinding.value ||
    !selectedEquipmentForBinding.value.id
  )
    return
  const equipmentId = selectedEquipmentForBinding.value.id
  try {
    const currentManagerIds = getEquipmentManagers(
      selectedEquipmentForBinding.value
    ).map((manager) => manager.id)
    const toAdd = selectedManagerIds.value.filter(
      (id) => !currentManagerIds.includes(id)
    )
    const toRemove = currentManagerIds.filter(
      (id) => !selectedManagerIds.value.includes(id)
    )

    const promises = []

    for (const managerId of toAdd) {
      const manager = reservationManagers.value.find((m) => m.id === managerId)
      if (manager) {
        const currentEquipmentIds = getManagedEquipment(manager).map(
          (eq) => eq.id
        )
        if (!currentEquipmentIds.includes(equipmentId)) {
          promises.push(
            assignManagedEquipment(managerId, [
              ...currentEquipmentIds,
              equipmentId
            ])
          )
        }
      }
    }

    for (const managerId of toRemove) {
      const manager = reservationManagers.value.find((m) => m.id === managerId)
      if (manager) {
        const currentEquipmentIds = getManagedEquipment(manager).map(
          (eq) => eq.id
        )
        const newEquipmentIds = currentEquipmentIds.filter(
          (id) => id !== equipmentId
        )
        promises.push(assignManagedEquipment(managerId, newEquipmentIds))
      }
    }

    if (promises.length > 0) {
      const outcomes = await Promise.allSettled(promises)
      await Promise.all([loadReservationManagers(), loadEquipment()])
      if (outcomes.some((result) => result.status === 'rejected'))
        throw new Error('部分绑定保存失败，已刷新当前关系，请检查后重试')
    }

    ElMessage.success('管理员绑定设置成功')
    equipmentManagerBindingDialogVisible.value = false
    await loadReservationManagers()
    await loadEquipment()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(
      error,
      '保存失败：' +
        (error.response?.data?.message || error.message || '未知错误')
    )
  }
})

const handleRemoveManagerFromEquipment = async (equipment, manager) => {
  try {
    const fullManager = reservationManagers.value.find(
      (m) => m.id === manager.id
    )
    if (!fullManager) return
    const currentEquipmentIds = getManagedEquipment(fullManager).map(
      (eq) => eq.id
    )
    const newEquipmentIds = currentEquipmentIds.filter(
      (id) => id !== equipment.id
    )
    await assignManagedEquipment(fullManager.id, newEquipmentIds)
    ElMessage.success('已移除管理员')
    await loadReservationManagers()
    await loadEquipment()
  } catch (error) {
    notifyError(error, '操作失败')
  }
}

const handleClearEquipmentManagers = async (equipment) => {
  try {
    await ElMessageBox.confirm(
      `确定要清空设备"${equipment.equipmentName}"的所有管理员绑定吗？`,
      '提示',
      { type: 'warning' }
    )
    const managers = getEquipmentManagers(equipment)
    const promises = managers.map((managerInfo) => {
      const fullManager = reservationManagers.value.find(
        (m) => m.id === managerInfo.id
      )
      if (!fullManager) return Promise.resolve()
      const currentEquipmentIds = getManagedEquipment(fullManager).map(
        (eq) => eq.id
      )
      const newEquipmentIds = currentEquipmentIds.filter(
        (id) => id !== equipment.id
      )
      return assignManagedEquipment(fullManager.id, newEquipmentIds)
    })
    const outcomes = await Promise.allSettled(promises)
    await Promise.all([loadReservationManagers(), loadEquipment()])
    if (outcomes.some((result) => result.status === 'rejected'))
      throw new Error('部分绑定保存失败，已刷新当前关系，请检查后重试')
    ElMessage.success('已清空所有管理员绑定')
    await loadReservationManagers()
    await loadEquipment()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '操作失败')
    }
  }
}

// 预约使用用户使用设备
const handleUseEquipment = (row) => {
  if (row.status !== 'AVAILABLE') {
    ElMessage.warning('该设备当前不可用')
    return
  }
  // 跳转到使用记录页面，并传递设备信息
  router.push({
    path: '/usage-records',
    query: { equipmentId: row.id }
  })
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
}

const getStatusType = (status) => {
  const types = {
    AVAILABLE: 'success',
    IN_USE: 'primary',
    MAINTENANCE: 'warning',
    DAMAGED: 'danger',
    RETIRED: 'info'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    AVAILABLE: '可用',
    IN_USE: '使用中',
    MAINTENANCE: '维护中',
    DAMAGED: '损坏',
    RETIRED: '已报废'
  }
  return texts[status] || status
}

// 获取部门名称（处理部门可能是对象或字符串的情况）
const getDepartmentName = (department) => {
  if (!department) return '-'
  if (typeof department === 'string') return department
  if (typeof department === 'object') {
    return department.deptName || department.name || department.code || '-'
  }
  return '-'
}

watch(isSystemAdmin, (val) => {
  if (val) {
    loadReservationManagers()
  }
})

watch(canManageConsumables, (val) => {
  if (val) {
    loadDepartmentsData()
  }
})

const loadedTabs = new Set()
const ensureTab = async (tab) => {
  if (loadedTabs.has(tab)) return
  loadedTabs.add(tab)
  if (tab === 'consumables') {
    await loadConsumables()
    if (canManageConsumables.value) {
      await Promise.all([
        loadDepartmentsData(),
        getUsers().then((r) => {
          allUsers.value = r.data || []
        })
      ])
    }
  } else if (tab === 'manager-binding' && isSystemAdmin.value)
    await loadReservationManagers()
  else if (tab === 'repairs' && canManageConsumables.value) await loadRepairTickets()
}
watch(activeTab, (tab) =>
  ensureTab(tab).catch(() => {
    loadedTabs.delete(tab)
  })
)
watch(repairStatus, () => { if (activeTab.value === 'repairs') loadRepairTickets() })
const loadRepairTickets = async () => {
  repairLoading.value = true; repairError.value = ''
  try { repairTickets.value = (await getRepairTickets(repairStatus.value ? { status: repairStatus.value } : {})).data || [] }
  catch (error) { repairError.value = errorText(error, '加载维修工单失败') }
  finally { repairLoading.value = false }
}
const startRepairTicket = async row => {
  try { await updateRepairTicket(row.id, { status: 'IN_PROGRESS' }); ElMessage.success('已开始处理'); await loadRepairTickets() }
  catch (error) { notifyError(error, '更新工单失败') }
}
const closeRepairTicket = async row => {
  try {
    const { value } = await ElMessageBox.prompt('请输入维修处理说明。', '完成维修', { inputPlaceholder: '例如：更换电源后测试正常', inputValidator: value => value?.trim() ? true : '请填写处理说明' })
    await updateRepairTicket(row.id, { status: 'CLOSED', resolution: value.trim(), outcome: 'RESTORED' })
    ElMessage.success('维修工单已关闭'); await Promise.all([loadRepairTickets(), loadEquipment()])
  } catch (error) { if (error !== 'cancel' && error !== 'close') notifyError(error, '关闭工单失败') }
}
const equipmentSteps = [
  { title: '基本信息', description: '填写设备编号、名称和当前状态' },
  { title: '规格与说明', description: '补充型号、厂商及使用说明，均可选填' }
]
const consumableSteps = [
  { title: '基本信息', description: '填写耗材名称、编码和计量单位' },
  { title: '库存与说明', description: '核对库存及预警值，再补充规格说明' }
]
const validateEquipmentStep = (step) =>
  step === 0 &&
  (!form.value.equipmentCode?.trim() || !form.value.equipmentName?.trim())
    ? '请填写设备编号和设备名称'
    : true
const validateConsumableStep = (step) => {
  if (step === 0)
    return consumableForm.value.itemCode?.trim() &&
      consumableForm.value.name?.trim()
      ? true
      : '请填写耗材编码和名称'
  const values = [
    consumableForm.value.totalQuantity,
    consumableForm.value.availableQuantity,
    consumableForm.value.warningStock
  ]
  if (values.some((value) => !Number.isInteger(value) || value < 0))
    return '总库存、可用数和预警值必须为非负整数'
  if (values[1] > values[0]) return '可用数不能超过总库存，请核对后保存'
  return true
}
const validateBorrow = () => {
  if (
    !Number.isInteger(borrowForm.value.quantity) ||
    borrowForm.value.quantity < 1
  )
    return '请填写有效的借用数量'
  if (
    borrowForm.value.quantity >
    (selectedConsumable.value?.availableQuantity || 0)
  )
    return '可用库存不足，请调整借用数量'
  if (!resolveBorrowUserId() && !resolveBorrowDepartmentId())
    return '请选择借用用户或部门'
  return true
}

watch(
  () => [
    dialogVisible.value,
    consumableDialogVisible.value,
    borrowDialogVisible.value,
    managerBindingDialogVisible.value,
    equipmentManagerBindingDialogVisible.value
  ],
  () => {
    managementError.value = ''
  }
)

onMounted(async () => {
  await Promise.allSettled([loadEquipment(), ensureTab(activeTab.value)])
})
</script>

<style scoped>
.equipment {
  padding: 20px;
}
</style>
