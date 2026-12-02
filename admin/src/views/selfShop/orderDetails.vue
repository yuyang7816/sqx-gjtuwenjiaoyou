<template>
  <div class="nf-detail-page">
    <div class="nf-page-hero">
      <a href="#" class="nf-back-link" @click.prevent="prev">
        <icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
        返回
      </a>
      <span class="nf-page-hero__badge">自营商城</span>
      <h2 class="nf-page-hero__title">订单详情</h2>
      <p class="nf-page-hero__desc">查看自营商城订单完整信息，包含订单状态、商品明细、发货与收货及物流信息</p>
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
                <span v-if="tableData.status == 1">待付款</span>
                <span v-if="tableData.status == 2">待发货</span>
                <span v-if="tableData.status == 3">已发货</span>
                <span v-if="tableData.status == 4">已收货</span>
                <span v-if="tableData.status == 5">已取消</span>
                <span v-if="tableData.status == 6">退款中</span>
                <span v-if="tableData.status == 7">已退款</span>
                <span v-if="tableData.status === 8">拒绝退款</span>
                <span v-if="tableData.status === 9">拼团中</span>
                <span v-if="tableData.status === 10">已评价</span>
              </span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">支付方式</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">
                <span class="nf-text-brand" v-if="tableData.payWay === 1">app微信</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 2">微信公众号</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 3">微信小程序</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 4">app支付宝</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 5">H5支付宝</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 6">零钱</span>
                <span class="nf-text-brand" v-if="tableData.payWay === 7">积分</span>
                <span v-if="tableData.payWay === null || tableData.payWay === ''">未支付</span>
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
              <el-table-column label="商品标题" min-width="140">
                <template slot-scope="scope">
                  <span>{{ scope.row.title }}</span>
                  <div class="nf-product-spec">规格：{{ scope.row.detailJson ? scope.row.detailJson : '-' }}</div>
                </template>
              </el-table-column>
              <el-table-column label="商品价格" width="120">
                <template slot-scope="scope">
                  <span>￥{{ scope.row.price }} x {{ scope.row.number }}</span>
                </template>
              </el-table-column>
              <el-table-column label="运费" width="80">
                <template slot-scope="scope">
                  <span>￥{{ scope.row.postagePrice }}</span>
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
            <div class="nf-detail-item nf-detail-item--full">
              <span class="nf-detail-item__label">收货地址</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.provinces }}{{ tableData.detail }}</span>
            </div>
          </div>
        </div>

        <div class="nf-info-card" v-if="tableData.isExpress == 1">
          <div class="nf-info-card__head">
            <i class="el-icon-box"></i>
            <span>物流信息</span>
          </div>
          <div class="nf-detail-grid nf-detail-grid--single" v-if="tableData.status == 3 || tableData.status == 4">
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

        <div class="nf-info-card" v-else>
          <div class="nf-info-card__head">
            <i class="el-icon-present"></i>
            <span>虚拟商品信息</span>
          </div>
          <div class="nf-detail-grid nf-detail-grid--single">
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">商品标题</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ virtualData.title }}</span>
            </div>
            <div class="nf-detail-item">
              <span class="nf-detail-item__label">兑换码</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ virtualData.content }}</span>
            </div>
            <div class="nf-detail-item nf-detail-item--full">
              <span class="nf-detail-item__label">兑换地址</span>
              <span class="nf-detail-item__value nf-detail-item__value--text">{{ virtualData.linkUrl }}</span>
            </div>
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
        discussData: '',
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
      // 获取评价数据
      discusselect() {
        let id = this.$route.query.id
        let page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl2('/selfGoodsComment/findByOrderId'),
          method: 'get',
          params: this.$http.adornParams({
            'orderId': id
          })
        }).then(({
          data
        }) => {
          if (data && data.status == 0) {
            this.tableDataLoading = false
            let returnData = data.data;
            this.discussData = returnData
          } else {
            this.$message.error(data.msg)
          }

        })
      },
      // 返回上一级
      prev() {
        this.$router.back()
      },
      // 获取订单详情数据
      dataSelect() {
        let id = this.$route.query.id
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('orders/find'),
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
          this.virtualId = returnData.virtualId
          console.log(this.virtualId)
          this.$http({
            url: this.$http.adornUrl('selfGoodsVirtual/find'),
            method: 'get',
            params: this.$http.adornParams({
              'id': this.virtualId
            })
          }).then(({
            data
          }) => {
            this.tableDataLoading = false
            let returnData = data.data;
            this.virtualData = returnData
          })
        })
      }
    },
    activated() {
      this.dataSelect()
      this.discusselect()
    }
  };
</script>

<style scoped="scoped">
  .nf-detail-page {
    min-width: 0;
  }

  .nf-back-link {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    margin-bottom: 12px;
    font-size: 14px;
    color: var(--nf-text-secondary, #909399);
    text-decoration: none;
  }

  .nf-back-link:hover {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-back-link__icon {
    width: 1.2em;
    height: 1.2em;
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

  .nf-detail-item--full {
    grid-column: 1 / -1;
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

  .nf-product-spec {
    margin-top: 4px;
    font-size: 12px;
    color: var(--nf-text-secondary, #909399);
    line-height: 1.4;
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
