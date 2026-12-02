<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购管理</span>
      <h2 class="nf-page-hero__title">门店列表</h2>
      <p class="nf-page-hero__desc">管理团购商户下属门店，支持按门店名称筛选，以及添加、修改、删除与跳转订单</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="门店名称">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入门店名称"
            v-model="storeName"></el-input>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
          <el-button size="mini" type="primary" icon="el-icon-plus" :disabled="!isAuth('merchantList:add')"
            @click="addStore">添加门店</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card">
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column fixed prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="storeName" label="门店名称" width="120">
        </el-table-column>
        <el-table-column prop="legal" label="负责人">
        </el-table-column>
        <el-table-column prop="legalPhone" label="负责人电话">
        </el-table-column>
        <el-table-column prop="address" label="门店地址" width="200">
        </el-table-column>
        <el-table-column prop="startTime" label="门店营业开始时间">
        </el-table-column>
        <el-table-column prop="endTime" label="门店营业结束时间">
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <div class="nf-table-actions">
              <el-button size="mini" type="primary" :disabled="!isAuth('merchantList:update')"
                @click="merchDetails(scope.row)">修改
              </el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('merchantList:delete')"
                @click="deleteuser(scope.row)">删除
              </el-button>
              <el-button size="mini" type="primary" @click="orderStore(scope.row)">订单
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-pagination-wrap">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page" layout="total,sizes, prev, pager, next"
          :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        limit: 5,
        page: 1,
        storeName: '',
        formLabelWidth: '200px',
        tableDataLoading: true,
        dialogFormVisible: false,
        tableData: [],
        userData: [],
      }
    },
    methods: {
      handleSizeChange(val) {
        this.size = val
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val
        this.dataSelect()
      },
      // 查询
      select() {
        this.dataSelect()
      },
      // 重置
      cleans() {
        this.storeName = ''
        this.dataSelect()
      },
      // 门店订单
      orderStore(row) {
        console.log(row)
        this.$router.push({
          path: '/orderStore',
          query: {
            merchantId: row.merchantId
          }
        });
      },
      // 门店详情
      shopDetail(row) {
        console.log(row)
        this.$router.push({
          path: '/shopDetail',
          query: {
            merchantId: row.merchantId
          }
        });
      },
      // 图标上传
      handleAvatarSuccess(file) {
        this.form.logo = file.data;
      },
      // 添加门店
      addStore() {
        let merchantId = this.$route.query.merchantId
        this.$router.push({
          path: '/Storeadd',
          query: {
            merchantId: merchantId
          }
        });
      },
      // 修改门店
      merchDetails(row) {
        console.log(row)
        this.$router.push({
          path: '/Storeamend',
          query: {
            id: row.id,
            merchantId: row.merchantId
          }
        });
      },
      // 获取数据列表
      dataSelect() {
        let page = this.page - 1
        let merchantId = this.$route.query.merchantId
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('merchantStore/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': page,
            'limit': this.limit,
            'merchantId': merchantId,
            'storeName': this.storeName
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.tableData = returnData
        })
      },
      //删除门店
      deleteuser(row) {
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`merchantStore/deleteById/?id=${row.id}`),
            method: 'post',
            params: this.$http.adornData({})
          }).then(({
            data
          }) => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.dataSelect()
              }
            })
          })
        })
      }
    },
    activated() {
      this.dataSelect()
    }
  }
</script>

<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
  }

  .nf-filter-input {
    width: 160px;
  }

  .nf-filter-actions .el-button + .el-button {
    margin-left: 8px !important;
    margin-top: 0 !important;
  }

  .nf-table-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-table-actions .el-button {
    margin: 0 !important;
  }

  .nf-pagination-wrap {
    text-align: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--nf-border, #E8EAED);
  }
</style>
