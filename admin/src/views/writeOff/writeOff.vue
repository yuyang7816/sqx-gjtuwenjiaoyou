<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购管理</span>
      <h2 class="nf-page-hero__title">团购核销</h2>
      <p class="nf-page-hero__desc">输入核销券码完成团购订单核销，支持按日期筛选查看已核销记录</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-tickets"></i>
        <span>核销操作</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="writeOff">
        <el-form-item label="核销券码">
          <el-input
            class="nf-filter-input nf-filter-input--wide"
            v-model="secretKey"
            clearable
            placeholder="请输入核销券码"
            @keydown.enter.native="writeOff">
          </el-input>
        </el-form-item>
        <el-form-item label="核销日期">
          <el-date-picker
            class="nf-filter-date"
            v-model="recordDate"
            type="date"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
            clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-circle-check" @click="writeOff">核销</el-button>
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-tabs v-model="activeName" class="nf-tabs-bar">
      <el-tab-pane label="核销记录" name="first">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableData">
            <el-table-column fixed prop="img" label="商品图片" width="90">
              <template slot-scope="scope">
                <img :src="scope.row.img" alt="" class="nf-goods-thumb">
              </template>
            </el-table-column>
            <el-table-column prop="title" label="商品标题" min-width="180">
            </el-table-column>
            <el-table-column prop="orderNum" label="订单号" width="200">
            </el-table-column>
            <el-table-column prop="mobile" label="手机号" width="120">
            </el-table-column>
            <el-table-column prop="payMoney" label="支付金额" width="120">
              <template slot-scope="scope">
                <span class="nf-price-text">{{ scope.row.payMoney | numFilter }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <span class="nf-text-accent" v-if="scope.row.status === 4">已核销</span>
                <span class="nf-text-muted" v-else>异常</span>
              </template>
            </el-table-column>
            <el-table-column prop="finishTime" label="核销时间" width="160">
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :page-sizes="[5, 10, 15, 20]"
              :page-size="size"
              :current-page="page"
              layout="total,sizes, prev, pager, next"
              :total="totalnum">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        secretKey: '',
        merchantId: '',
        recordDate: '',
        size: 10,
        page: 1,
        totalnum: 0,
        activeName: 'first',
        tableDataLoading: false,
        tableData: []
      }
    },
    filters: {
      numFilter(value) {
        let realVal = ''
        if (!isNaN(value) && value !== '') {
          realVal = parseFloat(value).toFixed(2)
        } else {
          realVal = '--'
        }
        return realVal
      }
    },
    methods: {
      resolveMerchantId() {
        this.merchantId = this.$route.query.merchantId || this.$route.query.shopId || ''
      },
      writeOff() {
        if (!this.secretKey) {
          this.$message({
            message: '请输入核销券码！',
            type: 'warning',
            duration: 1500
          })
          return
        }
        if (!this.merchantId) {
          this.$message({
            message: '缺少商家参数，请从商家入口进入核销页',
            type: 'warning',
            duration: 2000
          })
          return
        }
        this.$http({
          url: this.$http.adornUrl('groupOrders/confirm'),
          method: 'get',
          params: this.$http.adornParams({
            merchantId: this.merchantId,
            secretKey: this.secretKey,
            merchantStoreId: 0
          })
        }).then(({ data }) => {
          if (data.status == 0) {
            this.secretKey = ''
            this.$message({
              message: '核销成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.page = 1
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500
            })
          }
        })
      },
      handleSizeChange(val) {
        this.size = val
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val
        this.dataSelect()
      },
      select() {
        this.page = 1
        this.dataSelect()
      },
      cleans() {
        this.recordDate = ''
        this.page = 1
        this.dataSelect()
      },
      dataSelect() {
        this.resolveMerchantId()
        const page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupOrders/findMerchantList'),
          method: 'get',
          params: this.$http.adornParams({
            page: page,
            size: this.size,
            merchantId: this.merchantId,
            status: '4',
            time: this.recordDate || ''
          })
        }).then(({ data }) => {
          this.tableDataLoading = false
          if (data.status == 0 && data.data) {
            this.tableData = data.data.content || []
            this.totalnum = data.data.totalElements || 0
          } else {
            this.tableData = []
            this.totalnum = 0
          }
        }).catch(() => {
          this.tableDataLoading = false
        })
      }
    },
    activated() {
      this.resolveMerchantId()
      this.dataSelect()
    },
    mounted() {
      this.resolveMerchantId()
      this.dataSelect()
    }
  }
</script>

<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
  }

  .nf-filter-input {
    width: 150px;
  }

  .nf-filter-input--wide {
    width: 220px;
  }

  .nf-filter-date {
    width: 160px;
  }

  .nf-filter-actions .el-button + .el-button {
    margin-left: 8px !important;
    margin-top: 0 !important;
  }

  .nf-tabs-bar {
    margin-bottom: 0;
  }

  .nf-tabs-bar >>> .el-tabs__header {
    margin-bottom: 0;
    background: var(--nf-card-bg, #fff);
    border: 1px solid var(--nf-border, #E8EAED);
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 16px;
    box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, 0.06));
  }

  .nf-tabs-bar >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-tabs-bar .nf-table-card {
    margin-bottom: 0;
    border-radius: 0 0 8px 8px;
    margin-top: 0;
  }

  .nf-pagination-wrap {
    text-align: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--nf-border, #E8EAED);
  }

  .nf-goods-thumb {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 6px;
  }

  .nf-price-text {
    color: #f56c6c;
  }

  .nf-text-accent {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-text-muted {
    color: #999;
  }
</style>
