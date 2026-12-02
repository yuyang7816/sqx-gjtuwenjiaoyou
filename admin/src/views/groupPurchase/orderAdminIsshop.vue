<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <a href="#" class="nf-back-link" @click.prevent="prev">
        <icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
        返回
      </a>
      <span class="nf-page-hero__badge">团购订单</span>
      <h2 class="nf-page-hero__title">订单列表</h2>
      <p class="nf-page-hero__desc">管理商户团购订单，支持状态筛选与详情查看；数据中心提供收入与成交量统计，商户钱包支持余额修改与明细查询</p>
    </div>

    <div class="nf-filter-card" v-if="activeName === 'first'">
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
        <el-form-item label="订单号">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入订单号"
            v-model="orderNum"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="mobile"></el-input>
        </el-form-item>
        <el-form-item label="商品标题">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入商品标题"
            v-model="title"></el-input>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-filter-card" v-if="activeName === 'second'">
      <div class="nf-filter-card__head">
        <i class="el-icon-date"></i>
        <span>时间筛选</span>
      </div>
      <el-form :inline="true" class="nf-filter-form">
        <el-form-item label="查询维度">
          <el-select v-model="way" class="nf-filter-select" @change="animeDat">
            <el-option v-for="item in ways" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker class="nf-filter-date" v-model="info.stockDate" align="right" type="datetime"
            format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间" @change="timeDate">
          </el-date-picker>
        </el-form-item>
      </el-form>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
      <el-tab-pane label="订单中心" name="first">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableData">
            <el-table-column fixed prop="img" label="商品图片">
              <template slot-scope="scope">
                <img :src="scope.row.img" alt="" class="nf-goods-thumb">
              </template>
            </el-table-column>
            <el-table-column prop="title" label="商品标题" width="200">
            </el-table-column>
            <el-table-column prop="price" label="商品价格">
              <template slot-scope="scope">
                <span class="nf-price-text">{{scope.row.price | numFilter}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="number" label="商品个数">
            </el-table-column>
            <el-table-column prop="goods.startUseTime" label="开始使用时间" width="150">
            </el-table-column>
            <el-table-column prop="goods.endUseTime" label="结束使用时间" width="150">
            </el-table-column>
            <el-table-column prop="goods.createTime" label="商品生效时间" width="150">
            </el-table-column>
            <el-table-column prop="goods.endTime" label="商品结束时间" width="150">
            </el-table-column>
            <el-table-column prop="goods.useRule" label="商品使用规则" width="250">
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
            <el-table-column prop="consignee" label="下单人" width="120">
            </el-table-column>
            <el-table-column prop="mobile" label="手机号" width="120">
            </el-table-column>
            <el-table-column prop="payMoney" label="支付金额" width="120">
              <template slot-scope="scope">
                <span class="nf-price-text nf-price-text--link">{{scope.row.payMoney | numFilter}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="commissionPrice" label="平台扣除比例" width="120">
              <template slot-scope="scope">
                <span class="nf-price-text">{{scope.row.commissionPrice | numFilter}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="payWay" label="支付方式">
              <template slot-scope="scope">
                <span class="nf-text-accent" v-if="scope.row.payWay === 1 ">APP微信</span>
                <span class="nf-text-accent" v-if="scope.row.payWay === 2 ">公众号微信</span>
                <span class="nf-text-accent" v-if="scope.row.payWay === 3 ">小程序微信</span>
                <span class="nf-text-accent" v-if="scope.row.payWay === 4 ">app支付宝</span>
                <span class="nf-text-accent" v-if="scope.row.payWay === 5 ">H5支付宝</span>
                <span class="nf-text-accent" v-if="scope.row.payWay === 6 ">零钱</span>
                <span v-if="scope.row.payWay === null ">未支付</span>
              </template>
            </el-table-column>
            <el-table-column fixed="right" prop="status" label="订单状态">
              <template slot-scope="scope">
                <span class="nf-text-accent" v-if="scope.row.status === 1 ">待付款</span>
                <span class="nf-text-accent" v-if="scope.row.status === 2 ">待使用</span>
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
                <el-button class="nf-action-btn-gap" v-if="scope.row.status === 2 " size="mini" type="primary"
                  @click="refundClick(scope.row)">退款
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[5, 10, 15, 20]" :page-size="size" :current-page="page" layout="total,sizes, prev, pager, next"
              :total="totalnum">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="数据中心" name="second">
        <div class="nf-table-card">
          <div class="nf-kpi-grid">
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">总收入</div>
              <div class="nf-kpi-card__value">
                <span>{{sumincome | numFilter}}</span>
                <span class="nf-kpi-card__unit">元</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">当前收入</div>
              <div class="nf-kpi-card__value">
                <span>{{income | numFilter}}</span>
                <span class="nf-kpi-card__unit">元</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">微信收入</div>
              <div class="nf-kpi-card__value">
                <span>{{wxincome | numFilter}}</span>
                <span class="nf-kpi-card__unit">元</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">支付宝收入</div>
              <div class="nf-kpi-card__value">
                <span>{{zfbincome | numFilter}}</span>
                <span class="nf-kpi-card__unit">元</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">余额</div>
              <div class="nf-kpi-card__value">
                <span>{{yueicome | numFilter}}</span>
                <span class="nf-kpi-card__unit">元</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">订单年成交量</div>
              <div class="nf-kpi-card__value">
                <span>{{ordersum0}}</span>
                <span class="nf-kpi-card__unit">件</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">订单月成交量</div>
              <div class="nf-kpi-card__value">
                <span>{{ordersum1}}</span>
                <span class="nf-kpi-card__unit">件</span>
              </div>
            </div>
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">订单日成交量</div>
              <div class="nf-kpi-card__value">
                <span>{{ordersum2}}</span>
                <span class="nf-kpi-card__unit">件</span>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="商户钱包" name="third">
        <div class="nf-table-card">
          <div class="nf-kpi-grid nf-kpi-grid--single">
            <div class="nf-kpi-card">
              <div class="nf-kpi-card__label">钱包</div>
              <div class="nf-kpi-card__value nf-kpi-card__value--with-action">
                <span>{{shopMoney | numFilter}}</span>
                <span class="nf-kpi-card__unit">元</span>
                <el-button size="mini" type="primary" class="nf-wallet-edit-btn"
                  :disabled="!isAuth('shopAdminTg:update')" @click="rechargenone()">修改</el-button>
              </div>
            </div>
          </div>
          <el-table v-loading="tableDataLoading" :data="walletData.list">
            <el-table-column prop="id" label="编号" width="100">
            </el-table-column>
            <el-table-column prop="title" label="标题">
            </el-table-column>
            <el-table-column prop="content" label="内容">
            </el-table-column>
            <el-table-column prop="num" label="金额" width="150">
              <template slot-scope="scope">
                <span v-if="scope.row.type==1" class="nf-money-in">+{{scope.row.money}}</span>
                <span v-if="scope.row.type==2" class="nf-price-text">-{{scope.row.money}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChangems" @current-change="handleCurrentChangems"
              :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
              layout="total,sizes, prev, pager, next,jumper" :total="walletData.totalCount">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-dialog title="修改金额" :visible.sync="dialogFormVisible2" center>
        <div style="margin-bottom: 10px;">
          <span style="width: 200px;display: inline-block;text-align: right;">修改类型：</span>
          <el-radio-group v-model="type">
            <el-radio :label="1">添加</el-radio>
            <el-radio :label="2">减少</el-radio>
          </el-radio-group>
        </div>
        <div style="margin-bottom: 10px;">
          <span style="width: 200px;display: inline-block;text-align: right;">金额：</span>
          <el-input style="width:50%;" v-model="money" type="number" :min="0" :max="100" :controls="false"
            placeholder="请输入金额">
          </el-input>
        </div>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisible2 = false">取 消</el-button>
          <el-button type="primary" @click="StairNoticeTo1()">确 定</el-button>
        </div>
      </el-dialog>
    </el-tabs>
  </div>
</template>
<script>
  export default {
    data() {
      return {
        size: 10,
        page: 1,
        id: '',
        title: '',
        mobile: '',
        orderNum: '',
        status: 0,
        sumincome: '',
        totalnum: 0,
        income: '',
        wxincome: '',
        zfbincome: '',
        yueicome: '',
        ordersum0: '',
        ordersum1: '',
        ordersum2: '',
        expressName: '',
        expressNumber: '',
        info: {
          stockDate: this.getNowTime(), //日期
        },
        way: 3,
        ways: [{
          value: 3,
          label: '按天查询'
        }, {
          value: 2,
          label: '按月查询'
        }, {
          value: 1,
          label: '按年查询'
        }],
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
        shopMoney: 0,
        walletData: {},
        dialogFormVisible2: false,
        money: '',
        type: '',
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
      // 发货
      colonelClick(rows) {
        if (rows.status == 2) {
          this.dialogFormVisible = true
          this.id = rows.id
        } else {
          this.$message({
            message: '只有待发货订单才能发货',
            type: 'error',
            duration: 2500
          })
        }
      },
      deliverNoticeTo() {
        if (this.expressName == '') {
          this.$message({
            message: '请输入快递公司',
            type: 'error',
            duration: 1500
          })
          return
        }
        if (this.expressNumber == '') {
          this.$message({
            message: '请输入快递单号',
            type: 'error',
            duration: 1500
          })
          return
        }
        this.$http({
          url: this.$http.adornUrl('groupOrders/express'),
          method: 'get',
          params: this.$http.adornParams({
            'id': this.id,
            'expressName': this.expressName,
            'expressNumber': this.expressNumber
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.dialogFormVisible = false
            let returnData = data.data;
            this.orderName = returnData.expressName
            this.orderNumber = returnData.expressNumber
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.expressName = ''
                this.expressNumber = ''
                this.dataSelect()
              }
            })
          }
        })
      },
      // 详情
      orderDetails(id) {
        this.$router.push({
          path: '/groupOrderDetails',
          query: {
            id: id
          }
        })
      },
      //处理默认选中当前日期
      getNowTime() {
        var now = new Date()
        var year = now.getFullYear() //得到年份
        var month = now.getMonth() //得到月份
        var date = now.getDate() //得到日期
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      // 日期选择
      animeDat(value) {
        let vanumber = value
        if (vanumber === 3) {
          this.moneySelect()
          this.orderSelect()
        }
        if (vanumber === 2) {
          // this.info.stockDate = this.info.stockDate.substring(0, 7)
          this.moneySelect()
          this.orderSelect()
          // this.info.stockDate = this.getNowTime()
        }
        if (vanumber === 1) {
          // this.info.stockDate = this.info.stockDate.substring(0, 4)
          this.moneySelect()
          this.orderSelect()
          // this.info.stockDate = this.getNowTime()
        }
      },
      timeDate() {
        this.moneySelect()
        this.orderSelect()
      },
      handleSizeChange(val) {
        this.size = val;
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val;
        this.dataSelect()
      },
      handleSizeChangems(val) {
        this.size = val;
        this.qianbaoSelect()
      },
      handleCurrentChangems(val) {
        this.page = val;
        this.qianbaoSelect()
      },

      handleClick(tab, event) {
        if (tab._props.label == '订单中心') {
          this.page = 1
          this.size = 10
          this.dataSelect()
        }
        if (tab._props.label == '数据中心') {
          this.moneySelect()
          this.orderSelect()
        }
        if (tab._props.label == '商户钱包') {
          this.page = 1
          this.size = 10
          this.shouyiSelect()
          this.qianbaoSelect()
        }

      },
      //搜索
      select() {
        this.page = 1
        this.size = 5
        this.dataSelect()
      },
      // 重置
      cleans() {
        this.orderNum = ''
        this.title = ''
        this.mobile = ''
        this.status = 0
        this.dataSelect()
      },
      // 退款
      refundClick(row) {

        this.$confirm(`确定退款?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('groupOrders/cancelsAdmin'),
            method: 'get',
            params: this.$http.adornParams({
              'id': row.id
            })
          }).then(({
            data
          }) => {
            if (data.status == 0) {
              this.$message({
                message: '退款成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            }
            if (data.status == -1) {
              this.$message({
                message: data.msg,
                type: 'error',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            }
          })
        }).catch(() => {})

      },
      // 获取订单数据
      dataSelect() {
        var merchantId = this.$route.query.isShop
        let page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupOrders/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': page,
            'size': this.size,
            'orderNum': this.orderNum,
            'title': this.title,
            'mobile': this.mobile,
            'status': this.status,
            'merchantId': merchantId
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data;
          this.tableData = returnData.content
          this.totalnum = returnData.totalElements
        })
      },
      // 收入金额统计
      moneySelect() {
        let page = this.page - 1
        var merchantId = this.$route.query.isShop
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupOrders/income'),
          method: 'get',
          params: this.$http.adornParams({
            'data': this.info.stockDate,
            'way': this.way,
            'merchantId': merchantId
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data;
          this.sumincome = returnData.sum0.toFixed(2)
          this.income = returnData.sum1.toFixed(2)
          this.wxincome = returnData.pay1.toFixed(2)
          this.zfbincome = returnData.pay2.toFixed(2)
          this.yueicome = returnData.pay3.toFixed(2)
        })
      },
      // 订单成交量统计
      orderSelect() {
        let page = this.page - 1
        var merchantId = this.$route.query.isShop
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupOrders/statistical'),
          method: 'get',
          params: this.$http.adornParams({
            'data': this.info.stockDate,
            'merchantId': merchantId
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data;
          this.ordersum0 = returnData.sum0
          this.ordersum1 = returnData.sum1
          this.ordersum2 = returnData.sum2

        })
      },
      // 返回上一级
      prev() {
        this.$router.back()
      },
      // 商户钱包
      shouyiSelect() {
        var merchantId = this.$route.query.isShop
        this.$http({
          url: this.$http.adornUrl('merchantMoney/selectMerchantMoney'),
          method: 'get',
          params: this.$http.adornParams({
            'merchantStoreId': merchantId
          })
        }).then(({
          data
        }) => {
          let returnData = data.data;
          this.shopMoney = returnData.money.toFixed(2)
        })
      },
      // 钱包明细
      qianbaoSelect() {
        var merchantId = this.$route.query.isShop
        this.$http({
          url: this.$http.adornUrl('merchantMoney/selectMerchantMoneyDetails'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.size,
            'merchantStoreId': merchantId
          })
        }).then(({
          data
        }) => {
          let returnData = data.data;
          this.walletData = returnData
        })
      },
      // 修改金额
      rechargenone() {
        this.money = this.shopMoney
        this.dialogFormVisible2 = true
      },
      StairNoticeTo1() {
        if (this.type == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择修改类型',
            type: 'warning'
          })
          return
        }
        if (this.money == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入金额',
            type: 'warning'
          })
          return
        }
        if (this.type == 2) {
          if (this.money > this.shopMoney) {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '输入金额最高为:' + this.shopMoney,
              type: 'warning'
            })
            return
          }
        } else {
          if (this.money <= 0) {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '请输入有效金额',
              type: 'warning'
            })
            return
          }
        }


        var merchantId = this.$route.query.isShop
        this.$http({
          url: this.$http.adornUrl('merchantMoney/updateMerchantMoney'),
          method: 'get',
          params: this.$http.adornParams({
            'merchantStoreId': merchantId,
            'type': this.type,
            'money': this.money
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: '修改成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.money = ''
                this.shouyiSelect()
                this.qianbaoSelect()
              }
            })
            this.dialogFormVisible2 = false
          } else {
            this.$message.error(data.msg)
          }

        })
      },
    },
    mounted() {
      this.dataSelect()
    }
  };
</script>
<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
  }

  .nf-back-link {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    color: var(--nf-text-secondary, #909399);
    text-decoration: none;
    margin-bottom: 12px;
  }

  .nf-back-link:hover {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-back-link__icon {
    width: 1.2em;
    height: 1.2em;
  }

  .nf-filter-input,
  .nf-filter-select {
    width: 150px;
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

  .nf-price-text--link {
    cursor: pointer;
  }

  .nf-text-accent {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-text-muted {
    color: #999;
  }

  .nf-money-in {
    color: #009900;
  }

  .nf-action-btn-gap {
    margin-top: 10px;
  }

  .nf-kpi-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;
  }

  .nf-kpi-grid--single {
    grid-template-columns: repeat(4, 1fr);
    margin-bottom: 16px;
  }

  .nf-kpi-grid--single .nf-kpi-card {
    grid-column: span 1;
  }

  .nf-kpi-card {
    background: var(--nf-sidebar-bg-alt, #F7F8FA);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 8px;
    padding: 16px;
  }

  .nf-kpi-card__label {
    font-size: 13px;
    color: var(--nf-text-secondary, #909399);
    margin-bottom: 8px;
    line-height: 1.4;
  }

  .nf-kpi-card__value {
    font-size: 22px;
    font-weight: 600;
    color: var(--nf-brand, #ff56b6);
    line-height: 1.3;
  }

  .nf-kpi-card__value--with-action {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
  }

  .nf-kpi-card__unit {
    font-size: 13px;
    font-weight: 400;
    color: var(--nf-text-secondary, #909399);
    margin-left: 4px;
  }

  .nf-wallet-edit-btn {
    margin-left: 8px;
  }
</style>
