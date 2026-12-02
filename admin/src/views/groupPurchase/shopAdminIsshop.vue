<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <a href="#" class="nf-back-link" @click.prevent="prev">
        <icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
        返回
      </a>
      <span class="nf-page-hero__badge">团购商品</span>
      <h2 class="nf-page-hero__title">商品列表</h2>
      <p class="nf-page-hero__desc">管理商户团购商品，支持按标题与状态筛选，可发布、修改、删除商品及调整库存</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="商品标题">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入商品标题"
            v-model="title"></el-input>
        </el-form-item>
        <el-form-item label="商品状态">
          <el-select v-model="status" class="nf-filter-select" placeholder="请选择商品状态" @change="select(status)">
            <el-option v-for="item in statusmain" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
          <el-button size="mini" type="primary" icon="el-icon-plus" :disabled="!isAuth('shopAdminTg:add')"
            @click="addShop">发布商品</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card">
      <el-table v-loading="tableDataLoading" :data="tableData.content">
        <el-table-column fixed prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column fixed prop="coverImg" label="商品图片">
          <template slot-scope="scope">
            <img :src="scope.row.coverImg" alt="" class="nf-goods-thumb">
          </template>
        </el-table-column>
        <el-table-column prop="goods.goodsTitle" label="商户" width="200">
        </el-table-column>
        <el-table-column prop="title" label="商品标题" width="200">
        </el-table-column>
        <el-table-column prop="inventory" label="库存" width="150">
          <template slot-scope="scope">
            <span>{{scope.row.inventory ? scope.row.inventory : '0'}}</span>
            <el-button size="mini" :disabled="!isAuth('shopAdminTg:update')" class="nf-inventory-edit-btn"
              @click="xiugai(scope.row)">修改</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="商品原价">
          <template slot-scope="scope">
            <span class="nf-price-text">{{scope.row.originalPrice | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="商品价格">
          <template slot-scope="scope">
            <span class="nf-price-text">{{scope.row.price | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="commissionPrice" label="平台扣除比例">
          <template slot-scope="scope">
            <span class="nf-price-text">{{scope.row.commissionPrice | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="商品销量">
        </el-table-column>
        <el-table-column prop="buyReason" label="必买理由" width="200">
        </el-table-column>
        <el-table-column prop="status" label="商品状态">
          <template slot-scope="scope">
            <span class="nf-status-link" v-if="scope.row.status === 1 ">上架</span>
            <span class="nf-status-link" v-if="scope.row.status === 2 ">下架</span>
          </template>
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间" width="160">
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" :disabled="!isAuth('shopAdminTg:update')"
              @click="shopUpdates(scope.$index, scope.row)">修改
            </el-button>
            <el-button size="mini" type="danger" :disabled="!isAuth('shopAdminTg:delete')"
              @click="shopdeletes(scope.row)">删除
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

    <!-- 修改库存 -->
    <el-dialog title="修改库存" :visible.sync="dialogFormVisible2" center>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">库存：</span>
        <el-input style="width:50%;" v-model="proportion" type="number" :min="0" :controls="false"
          placeholder="修改库存"></el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible2 = false">取 消</el-button>
        <el-button type="primary" @click="StairNoticeTo2()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
  export default {
    data() {
      return {
        size: 5,
        page: 1,
        limit: 5,
        id: '',
        img: '',
        title: '',
        type: '',
        readonly: true,
        merchants: '',
        price: '',
        memberPrice: '',
        originalPrice: '',
        sales: '',
        status: 0,
        status2: '',
        descrition: '',
        totalnum: 0,
        imgUrl: '',
        linkUrl: '',
        value: [],
        storeName: '',
        classDatas: [],
        form1: {
          id: '',
          title: '',
          img: '',
          typeId: '',
          merchants: '',
          price: '',
          memberPrice: '',
          status: '',
          sales: '',
          descrition: '',
          originalPrice: '',
          createAt: ''
        },
        statusmain: [{
            value: 0,
            label: '全部'
          },
          {
            value: 1,
            label: '上架'
          },
          {
            value: 2,
            label: '下架'
          }
        ],
        statusmain2: [{
            value: 1,
            label: '上架'
          },
          {
            value: 2,
            label: '下架'
          }
        ],
        formLabelWidth: '200px',
        tableDataLoading: false,
        dialogFormVisible: false,
        typeDatas: [],
        advertData: [],
        tableData: [],
        // ·············
        dialogFormVisible2: false,
        proportion: '',
        userIdss: '',
        invitationCode: '',
      }
    },
    filters: {
      numFilter(value) {
        let realVal = ''
        if (!isNaN(value) && value !== '') {
          // 截取当前数据到小数点后三位
          let tempVal = parseFloat(value).toFixed(3)
          realVal = tempVal.substring(0, tempVal.length - 1)
        } else {
          realVal = '--'
        }
        return realVal
      }
    },
    methods: {
      handleChange(value) {
        this.value.forEach(element => {
          this.typeId = element;
        });
      },

      handleAvatarSuccess(file) {
        this.img = file.data;
      },
      handleAvatarSuccess2(file) {
        this.form1.img = file.data;
      },
      handleSizeChange(val) {
        this.limit = val;
        this.shopSelect()
      },
      handleCurrentChange(val) {
        this.page = val;
        this.shopSelect()
      },
      //搜索
      select() {
        this.page = 1
        this.limit = 5
        this.shopSelect()
      },
      // 重置
      cleans() {
        this.title = ''
        this.status = 0
        this.typeId = ''
        this.value = []
        this.shopSelect()
      },
      addShop() {
        this.$router.push({
          path: '/shopPublishTg'
        })
      },
      // 修改商品
      shopUpdates(index, rows) {
        this.$router.push({
          path: '/shopAmendTg',
          query: {
            id: rows.id
          }
        });
      },
      // 删除商品
      shopdeletes(row) {
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('groupGoods/delete'),
            method: 'get',
            params: this.$http.adornParams({
              'id': row.id
            })
          }).then(({
            data
          }) => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.shopSelect()
              }
            })
          })
        }).catch(() => {})
      },
      // 获取商品数据
      shopSelect() {
        var merchantId = this.$route.query.isShop
        let page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupGoods/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': page,
            'size': this.size,
            'type': this.type,
            'title': this.title,
            'status': this.status,
            'merchantId': merchantId
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data;
          this.tableData = returnData
          this.totalnum = returnData.totalElements
        })
      },
      // 返回上一级
      prev() {
        this.$router.back()
      },
      xiugai(row) {
        this.proportion = row.inventory
        this.userIdss = row.id
        this.dialogFormVisible2 = true
      },
      StairNoticeTo2() {
        this.$http({
          url: this.$http.adornUrl('groupGoods/updateGoodsInventory'),
          method: 'post',
          params: this.$http.adornParams({
            'id': this.userIdss,
            'inventory': this.proportion
          })
        }).then(({
          data
        }) => {
          console.log('data', data)
          if (data.status == 0) {
            this.$message({
              message: '修改成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.dialogFormVisible2 = false
                this.shopSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {}
            })
          }

        })
      },
    },
    mounted() {
      this.shopSelect()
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

  .nf-filter-input {
    width: 180px;
  }

  .nf-filter-select {
    width: 150px;
  }

  .nf-filter-actions .el-button + .el-button {
    margin-left: 8px !important;
    margin-top: 0 !important;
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
    border-radius: 4px;
    object-fit: cover;
  }

  .nf-price-text {
    color: #f56c6c;
  }

  .nf-status-link {
    color: var(--nf-brand, #ff56b6);
    cursor: pointer;
  }

  .nf-status-link:hover {
    color: var(--nf-brand-deep, #ff23a0);
  }

  .nf-inventory-edit-btn {
    color: var(--nf-brand, #ff56b6);
    background: transparent;
    border: none;
    padding: 0 4px;
    margin-left: 4px;
  }

  .nf-inventory-edit-btn:hover,
  .nf-inventory-edit-btn:focus {
    color: var(--nf-brand-deep, #ff23a0);
    background: transparent;
  }
</style>
