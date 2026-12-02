<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购商品</span>
      <h2 class="nf-page-hero__title">团购商品管理</h2>
      <p class="nf-page-hero__desc">管理平台团购商品，支持按标题与状态筛选，可发布、审核、修改、删除商品及设置推荐</p>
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
            <div v-if="scope.row.coverImg" class="nf-thumb-list">
              <div v-for="(item,index) in scope.row.coverImg.split(',')" :key="index" class="nf-thumb-item">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img class="nf-goods-thumb" :src="item" alt="" slot="reference">
                  <img class="nf-goods-preview" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else class="nf-no-img">暂无图片</div>
          </template>
        </el-table-column>
        <el-table-column prop="scShop.shopName" label="商户" width="200">
        </el-table-column>
        <el-table-column prop="title" label="商品标题" width="200">
        </el-table-column>
        <el-table-column prop="price" label="商品价格">
          <template slot-scope="scope">
            <span class="nf-price-text">{{scope.row.price | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="img" label="轮播图" width="210">
          <template slot-scope="scope">
            <div v-if="scope.row.img" class="nf-thumb-list">
              <div v-for="(item,index) in scope.row.img.split(',')" :key="index" class="nf-thumb-item">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img class="nf-goods-thumb" :src="item" alt="" slot="reference">
                  <img class="nf-goods-preview" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else class="nf-no-img">暂无图片</div>
          </template>
        </el-table-column>
        <el-table-column prop="warmPrompt" label="详情图" width="210">
          <template slot-scope="scope">
            <div v-if="scope.row.warmPrompt" class="nf-thumb-list">
              <div v-for="(item,index) in scope.row.warmPrompt.split(',')" :key="index" class="nf-thumb-item">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img class="nf-goods-thumb" :src="item" alt="" slot="reference">
                  <img class="nf-goods-preview" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else class="nf-no-img">暂无图片</div>
          </template>
        </el-table-column>
        <el-table-column prop="descrition" label="团购套餐详情" width="350">
          <template slot-scope="scope">
            <div v-if="scope.row.reserve.length>0">
              <div v-for="(item,index) in scope.row.reserve" :key="index">
                · {{item.name}}&nbsp;&nbsp;({{item.num}}份)&nbsp;¥{{item.price}}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="商品销量">
        </el-table-column>
        <el-table-column prop="endTime" label="有效时间">
        </el-table-column>
        <el-table-column prop="startUseTime" label="使用时间">
        </el-table-column>
        <el-table-column prop="descrition" label="团购描述" width="200">
        </el-table-column>
        <el-table-column prop="buyReason" label="购买须知" width="200">
        </el-table-column>
        <el-table-column prop="useRule" label="使用规则" width="200">
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间" width="160">
        </el-table-column>
        <el-table-column prop="isRecommend" label="推荐" fixed="right">
          <template slot-scope="scope">
            <el-switch v-model="scope.row.isRecommend" @change="changeTj(scope.row.id,scope.row.isRecommend)"
              :active-value="openValue1" :inactive-value="closeValue1" active-color="#13ce66" inactive-color="#ff4949">
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="商品状态" fixed="right">
          <template slot-scope="scope">
            <span class="nf-status-pending" v-if="scope.row.status === 3 ">待审核</span>
            <el-switch v-if="scope.row.status === 1||scope.row.status === 2 " v-model="scope.row.status" @change="change(scope.row.id,scope.row.status)"
              :active-value="openValue" :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
            </el-switch>
            <span class="nf-status-rejected" v-if="scope.row.status === 4 ">已驳回</span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="160">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" :disabled="!isAuth('dynamic:shenhe')" v-if="scope.row.status === 3 "
              class="nf-action-btn" @click="advertshenhe(scope.row)">审核
            </el-button>
            <el-button size="mini" type="primary" class="nf-action-btn" :disabled="!isAuth('shopAdminTg:update')"
              @click="shopUpdates(scope.$index, scope.row)">修改
            </el-button>
            <el-button size="mini" type="danger" class="nf-action-btn" :disabled="!isAuth('shopAdminTg:delete')"
              @click="shopdeletes(scope.row)">删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-pagination-wrap">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange" :page-sizes="[5, 10, 15, 20]"
          :page-size="size" :current-page="page" layout="total,sizes, prev, pager, next" :total="totalnum">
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
    <!-- 审核弹框 -->
    <el-dialog title="审核" :visible.sync="dialogFormVisible3" center>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">审核结果：</span>
        <el-radio-group v-model="radio">
          <el-radio :label="1">通过</el-radio>
          <el-radio :label="4">驳回</el-radio>
        </el-radio-group>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible3= false">取 消</el-button>
        <el-button type="primary" @click="refuseto()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
  export default {
    data() {
      return {
        openValue: 1,
        closeValue: 2,
        openValue1: 1,
        closeValue1: 0,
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
          },
          {
            value: 3,
            label: '待审核'
          },
          {
            value: 4,
            label: '已驳回'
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
        dialogFormVisible3: false,
        radio:'',
        content:'',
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
            'status': this.status
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          if(data.data.content.length>0){
            for(var i in data.data.content){
              if(data.data.content[i].reserve){
                data.data.content[i].reserve = JSON.parse(data.data.content[i].reserve)
              }

              console.log(data.data.content[i].reserve)
            }
          }
          let returnData = data.data;
          this.tableData = returnData
          this.totalnum = returnData.totalElements
        })
      },
      // 状态
      change(id, status) {
        this.$http({
          url: this.$http.adornUrl('groupGoods/updateGoodsStatus'),
          method: 'post',
          params: this.$http.adornParams({
            'id': id,
            // 'status': status
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.shopSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {
                this.shopSelect()
              }
            })
          }
        })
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
      // 是否推荐
      changeTj(id, isRecommend) {
        this.$http({
          url: this.$http.adornUrl('groupGoods/updateGoodsIsRecommend'),
          method: 'post',
          params: this.$http.adornParams({
            'id': id,
            'isRecommend':isRecommend
            // 'status': status
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.shopSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {
                this.shopSelect()
              }
            })
          }
        })
      },
      // 审核
      advertshenhe(row, status) {

          this.radio = ''
          this.content = ''
        this.userIdss = row.id
        this.dialogFormVisible3 = true
      },
      //提交审核
      refuseto() {
        if (this.radio === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择审核结果',
            type: 'warning'
          });
          return
        }
        this.$http({
          url: this.$http.adornUrl('groupGoods/updateGoodsStatus'),
          method: 'post',
          params: this.$http.adornParams({
            'id': this.userIdss,
            'status': this.radio,
            // 'auditContent': this.content
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.dialogFormVisible3 = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.radio = ''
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
      dataSelect1() {
        if(this.$route.query.status){
          this.status = Number(this.$route.query.status)
        }else{
          this.status = 0
        }
        this.shopSelect()
      },
    },
    mounted() {
      if(this.$route.query.status){
        this.status = Number(this.$route.query.status)
      }else{
        this.status = 0
      }
      this.shopSelect()
    },
    watch: {
      '$route': 'dataSelect1'
    }
  };
</script>

<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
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

  .nf-thumb-list {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-thumb-item {
    display: inline-block;
    width: 60px;
  }

  .nf-goods-thumb {
    width: 50px;
    height: 50px;
    border-radius: 4px;
    object-fit: cover;
    margin-bottom: 4px;
    cursor: pointer;
  }

  .nf-goods-preview {
    width: 300px;
    height: auto;
    display: block;
  }

  .nf-no-img {
    color: var(--nf-text-secondary, #909399);
    font-size: 13px;
  }

  .nf-price-text {
    color: #f56c6c;
  }

  .nf-status-pending {
    color: #ff4949;
    cursor: pointer;
  }

  .nf-status-rejected {
    color: #e6a23c;
    cursor: pointer;
  }

  .nf-action-btn {
    margin: 3px;
  }
</style>
