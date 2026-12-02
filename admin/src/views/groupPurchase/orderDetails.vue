<template>
  <div class="nf-detail-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购管理</span>
      <h2 class="nf-page-hero__title">订单详情</h2>
      <p class="nf-page-hero__desc">查看团购订单完整信息，包含订单状态、商品明细、发货与收货信息</p>
    </div>

    <el-row :gutter="12" class="nf-detail-layout">
      <el-col :span="15">
        <div class="nf-info-card">
          <div class="nf-info-card__head">
            <i class="el-icon-document"></i>
            <span>订单信息</span>
          </div>
          <div class="nf-detail-grid">
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">订单号</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.orderNum }}</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">订单备注</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.descrition ? tableData.descrition : '暂无备注' }}</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">订单状态</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">
                <span v-if="tableData.status === 1">待付款</span>
                <span v-if="tableData.status === 2">待使用</span>
                <span v-if="tableData.status === 4">已使用</span>
                <span v-if="tableData.status === 5">已退款</span>
                <span v-if="tableData.status === 6">已取消</span>
              </span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">支付方式</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">
                <span class="nf-text-brand" v-if="tableData.payWay === 1">APP微信</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 2">公众号微信</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 3">小程序微信</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 4">app支付宝</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 5">H5支付宝</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 6">零钱</span>
                <span v-if="tableData.payWay === null">未支付</span>
              </span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">创建时间</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.createAt }}</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">付款时间</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.payTime }}</span>
            </div>
          </div>
        </div>

        <div class="nf-info-card">
          <div class="nf-info-card__head">
            <i class="el-icon-goods"></i>
            <span>商品信息</span>
          </div>
          <div class="nf-product-table-wrap">
            <el-table :data="productTableData" border>
              <el-table-column label="商品图片" width="80">
                <template slot-scope="scope">
                  <img :src="scope.row.img" alt="" class="nf-product-thumb">
                </template>
              </el-table-column>
              <el-table-column prop="title" label="商品标题" min-width="120">
              </el-table-column>
              <el-table-column label="开始使用时间" min-width="120">
                <template slot-scope="scope">
                  <span>{{ scope.row.goods && scope.row.goods.startUseTime }}</span>
                </template>
              </el-table-column>
              <el-table-column label="商品有效时间" min-width="120">
                <template slot-scope="scope">
                  <span>{{ scope.row.goods && scope.row.goods.endTime }}</span>
                </template>
              </el-table-column>
              <el-table-column label="商品使用规则" min-width="120">
                <template slot-scope="scope">
                  <span>{{ scope.row.goods && scope.row.goods.useRule }}</span>
                </template>
              </el-table-column>
              <el-table-column label="商品价格" width="100">
                <template slot-scope="scope">
                  <span>￥{{ scope.row.price }} x {{ scope.row.number }}</span>
                </template>
              </el-table-column>
              <el-table-column label="支付金额" width="100">
                <template slot-scope="scope">
                  <span>￥{{ scope.row.payMoney }}</span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </el-col>

      <el-col :span="9">
        <div class="nf-info-card">
          <div class="nf-info-card__head">
            <i class="el-icon-truck"></i>
            <span>发货信息</span>
          </div>
          <div class="nf-detail-grid nf-detail-grid--single">
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">发货人</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">官方</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">订单数量</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.number }}件</span>
            </div>
          </div>
        </div>

        <div class="nf-info-card">
          <div class="nf-info-card__head">
            <i class="el-icon-user"></i>
            <span>收货信息</span>
          </div>
          <div class="nf-detail-grid nf-detail-grid--single">
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">收货人</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.consignee }}</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">手机号</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.mobile }}</span>
            </div>
          </div>
        </div>

        <div class="nf-info-card">
          <div class="nf-info-card__head">
            <i class="el-icon-box"></i>
            <span>规则信息</span>
          </div>
          <div class="nf-detail-grid nf-detail-grid--single">
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">物流公司</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.expressName }}</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">运单号</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.expressNumber }}</span>
            </div>
          </div>
          <div class="nf-empty-tip" v-if="tableData.status !== 3 && tableData.status !== 4">
            暂无信息
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        id: '',
        expressName: '',
        expressNumber: '',
        orderName: '',
        orderNumber: '',
        virtualId: '',
        dialogFormVisible: false,
        tableData: {},
        virtualData: {},
      }
    },
    computed: {
      productTableData() {
        if (!this.tableData || !this.tableData.orderNum) {
          return []
        }
        return [this.tableData]
      }
    },
    methods: {
      // 获取订单详情数据
      dataSelect() {
        let id = this.$route.query.id
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupOrders/find'),
          method: 'get',
          params: this.$http.adornParams({
            'id': id
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data;
          this.tableData = returnData
        })
      }
    },
    activated() {
      this.dataSelect()
    }
  };
</script>

<style scoped="scoped">
  .nf-detail-page {
    min-width: 0;
  }

  .nf-detail-layout {
    margin: 0 !important;
  }

  .nf-info-card {
    background: var(--nf-card-bg, #fff);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 8px;
    padding: 16px;
    margin-bottom: 12px;
    box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, .06));
  }

  .nf-info-card__head {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    font-size: 14px;
    font-weight: 600;
    color: var(--nf-text-primary, #303133);
  }

  .nf-info-card__head i {
    color: var(--nf-brand, #ff56b6);
    font-size: 16px;
  }

  .nf-detail-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .nf-detail-grid--single {
    grid-template-columns: 1fr;
  }

  .nf-detail-item {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: 12px 16px;
    background: var(--nf-sidebar-bg-alt, #F7F8FA);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 6px;
    min-width: 0;
  }

  .nf-detail-item__label {
    font-size: 13px;
    color: var(--nf-text-regular, #606266);
    flex-shrink: 0;
    padding-right: 12px;
  }

  .nf-detail-item__value {
    font-size: 14px;
    font-weight: 500;
    color: var(--nf-text-primary, #303133);
    text-align: right;
    min-width: 0;
    word-break: break-all;
  }

  .nf-detail-item__value--text {
    font-weight: 400;
  }

  .nf-text-brand {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-product-table-wrap {
    margin-top: 0;
  }

  .nf-product-table-wrap >>> .el-table th {
    background: var(--nf-sidebar-bg-alt, #F7F8FA) !important;
    color: var(--nf-text-regular, #606266);
  }

  .nf-product-thumb {
    width: 40px;
    height: 40px;
    object-fit: cover;
    border-radius: 4px;
  }

  .nf-empty-tip {
    margin-top: 8px;
    padding: 12px 16px;
    font-size: 13px;
    color: var(--nf-text-secondary, #909399);
    background: var(--nf-sidebar-bg-alt, #F7F8FA);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 6px;
    text-align: center;
  }
</style>
