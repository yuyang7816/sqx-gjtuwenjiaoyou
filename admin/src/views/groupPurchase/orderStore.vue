<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购管理</span>
      <h2 class="nf-page-hero__title">门店订单</h2>
      <p class="nf-page-hero__desc">查看门店团购订单列表，支持按订单状态筛选与跳转订单详情</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="订单状态">
          <el-select v-model="status" class="nf-filter-select" placeholder="请选择订单状态" @change="select(status)">
            <el-option v-for="item in statusmain" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card">
      <el-table v-loading="tableDataLoading" :data="tableData.content">
        <el-table-column fixed prop="img" label="商品图片">
          <template slot-scope="scope">
            <img :src="scope.row.img" alt="" class="nf-table-avatar">
          </template>
        </el-table-column>
        <el-table-column prop="title" label="商品标题" width="200">
        </el-table-column>
        <el-table-column prop="price" label="商品价格">
          <template slot-scope="scope">
            <span class="nf-text-danger">{{scope.row.price | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="descrition" label="订单备注">
          <template slot-scope="scope">
            <span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="订单号" width="200">
          <template slot-scope="scope">
            <span>{{scope.row.orderNum}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="consignee" label="收货人" width="120">
        </el-table-column>
        <el-table-column prop="mobile" label="手机号" width="120">
        </el-table-column>
        <el-table-column prop="payMoney" label="支付金额" width="120">
          <template slot-scope="scope">
            <span class="nf-text-danger">{{scope.row.payMoney | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commissionPrice" label="佣金" width="120">
          <template slot-scope="scope">
            <span class="nf-text-danger">{{scope.row.commissionPrice | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payWay" label="支付方式">
          <template slot-scope="scope">
            <span class="nf-text-brand" v-if="scope.row.payWay === 1 ">微信</span>
            <span class="nf-text-brand" v-if="scope.row.payWay === 2 ">支付宝</span>
            <span class="nf-text-brand" v-if="scope.row.payWay === 3 ">零钱</span>
            <span class="nf-text-brand" v-if="scope.row.payWay === null ">未支付</span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" prop="status" label="订单状态">
          <template slot-scope="scope">
            <span class="nf-text-brand" v-if="scope.row.status === 1 ">待付款</span>
            <span class="nf-text-brand" v-if="scope.row.status === 2 ">待使用</span>
            <span class="nf-text-muted" v-if="scope.row.status === 4 ">已使用</span>
            <span class="nf-text-muted" v-if="scope.row.status === 5 ">已退款</span>
            <span class="nf-text-muted" v-if="scope.row.status === 6 ">已取消</span>
          </template>
        </el-table-column>
        <el-table-column prop="finishTime" label="使用时间" width="160">
          <template slot-scope="scope">
            <span>{{scope.row.finishTime?scope.row.finishTime:'未使用'}}</span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="100">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="orderDetails(scope.row.id)">详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-pagination-wrap">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange" :page-sizes="[5, 10, 15, 20]"
          :page-size="size" :current-page="page" layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
        </el-pagination>
      </div>
    </div>
  </div>
</template>
<script>
  export default {
    data() {
      return {
        size: 5,
        page: 1,
        status: 0,
        statusmain: [{
            value: 0,
            label: '全部'
          },
          {
            value: 1,
            label: '待付款'
          },
          {
            value: 2,
            label: '待使用'
          },
          {
            value: 4,
            label: '已使用'
          },
          {
            value: 5,
            label: '已退款'
          },
          {
            value: 6,
            label: '已取消'
          }
        ],
        formLabelWidth: '200px',
        activeName: 'first',
        tableDataLoading: false,
        dialogFormVisible: false,
        tableData: [],
      }
    },
    filters: {
      numFilter(value) {
        let realVal = ''
        if (!isNaN(value) && value !== '') {
          // 截取当前数据到小数点后两位
          realVal = parseFloat(value).toFixed(2)
        } else {
          realVal = '--'
        }
        return realVal
      }
    },
    methods: {
      // 详情
      orderDetails(id) {
        this.$router.push({
          path: '/orderDetails',
          query: {
            id: id
          }
        })
      },
      handleSizeChange(val) {
        this.size = val;
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val;
        this.dataSelect()
      },
      //搜索
      select() {
        this.page = 1
        this.size = 5
        this.dataSelect()
      },
      // 重置
      cleans() {
        this.status = 0
        this.dataSelect()
      },
      // 获取订单数据
      dataSelect() {
        let merchantId = this.$route.query.merchantId
        let page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('orders/findMerchantList'),
          method: 'get',
          params: this.$http.adornParams({
            'page': page,
            'size': this.size,
            'merchantId': merchantId,
            'status': this.status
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
  .nf-list-page {
    min-width: 0;
  }

  .nf-filter-select {
    width: 150px;
  }

  .nf-filter-actions .el-button + .el-button {
    margin-left: 8px !important;
    margin-top: 0 !important;
  }

  .nf-table-avatar {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 4px;
    vertical-align: middle;
  }

  .nf-text-danger {
    color: #f56c6c;
  }

  .nf-text-brand {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-text-muted {
    color: #999999;
  }

  .nf-pagination-wrap {
    text-align: center;
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--nf-border, #E8EAED);
  }
</style>
