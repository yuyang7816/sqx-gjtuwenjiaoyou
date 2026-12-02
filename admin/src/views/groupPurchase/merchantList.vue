<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购管理</span>
      <h2 class="nf-page-hero__title">团购商户</h2>
      <p class="nf-page-hero__desc">管理团购商户信息，支持按商户名称筛选，以及添加、修改、删除与跳转门店/订单</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="商户名称">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入商户名称"
            v-model="storeName"></el-input>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
          <el-button size="mini" type="primary" icon="el-icon-plus" :disabled="!isAuth('merchantList:add')"
            @click="addmerch">添加商户</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card">
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column fixed prop="merchantId" label="编号" width="80">
        </el-table-column>
        <el-table-column fixed prop="storeImg" label="商户图像" width="120">
          <template slot-scope="scope">
            <img src="../../assets/img/avatar.png" v-if="scope.row.storeImg == null || scope.row.storeImg == ''" alt=""
              class="nf-table-avatar">
            <img :src="scope.row.storeImg" v-else alt="" class="nf-table-avatar">
          </template>
        </el-table-column>
        <el-table-column prop="storeName" label="商户名称" width="300">
        </el-table-column>
        <el-table-column prop="legal" label="负责人">
        </el-table-column>
        <el-table-column prop="legalPhone" label="负责人手机号">
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <div class="nf-table-actions">
              <el-button size="mini" type="primary" @click="Storelist(scope.row)">商户门店
              </el-button>
              <el-button size="mini" type="primary" @click="orderMerch(scope.row)">商户订单
              </el-button>
              <el-button size="mini" type="primary" :disabled="!isAuth('merchantList:update')"
                @click="orderAmend(scope.row)">商户修改
              </el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('merchantList:delete')"
                @click="deleteuser(scope.row)">删除商户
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
    <!-- 添加商户-->
    <el-dialog title="添加商户" :visible.sync="dialogFormVisible1" center>
      <div style="margin-bottom: 10px;display: flex;">
        <span style="width: 200px;display: inline-block;text-align: right;">商户图像：</span>
        <div
          style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
          <el-upload class="avatar-uploader" v-model="storeImg"
            :action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
            :on-success="handleAvatarSuccess1">
            <img v-if="storeImg" :src="storeImg" class="avatar"
              style="border-radius: 6px;width: 148px;height: 148px;" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </div>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">商户名称：</span>
        <el-input style="width:50%;" v-model="storeName" placeholder="请输入商户名称"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">负责人：</span>
        <el-input style="width: 50%;" v-model="legal" placeholder="请输入负责人"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">负责人手机号：</span>
        <el-input style="width: 50%;" v-model="legalPhone" placeholder="请输入负责人手机号"></el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible1 = false">取 消</el-button>
        <el-button type="primary" @click="releasNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 修改商户-->
    <el-dialog title="修改商户" :visible.sync="dialogFormVisible" center>
      <el-form :model="form">
        <el-form-item label="商户图像：" :label-width="formLabelWidth">
          <div
            style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
            <el-upload class="avatar-uploader" v-model="form.storeImg"
              :action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
              :on-success="handleAvatarSuccess">
              <img v-if="form.storeImg" :src="form.storeImg" class="avatar"
                style="border-radius: 6px;width: 148px;height: 148px;" />
              <i v-else class="el-icon-plus avatar-uploader-icon"></i>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="商户名称：" :label-width="formLabelWidth">
          <el-input v-model="form.storeName" style="width:65%;"></el-input>
        </el-form-item>
        <el-form-item label="负责人：" :label-width="formLabelWidth">
          <el-input v-model="form.legal" style="width:65%;"></el-input>
        </el-form-item>
        <el-form-item label="负责人手机号：" :label-width="formLabelWidth">
          <el-input v-model="form.legalPhone" style="width:65%;"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="disposeNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        limit: 5,
        page: 1,
        storeName: '',
        legal: '',
        legalPhone: '',
        banStatus: '',
        storeImg: '',
        form: {
          auditTime: '',
          storeImg: '',
          auditYears: '',
          merchantId: '',
          companyAddressCity: '',
          companyAddressDetail: '',
          companyAddressDistrict: '',
          companyAddressProvince: '',
          companyCode: '',
          companyLicenseImg: '',
          companyName: '',
          companyTerm: '',
          createTime: '',
          idCardImg1: '',
          idCardImg2: '',
          idCardImg3: '',
          idCardNumber: '',
          idCardType: '',
          idCardValidTimeEnd: '',
          idCardValidTimeStart: '',
          latitude: '',
          legal: '',
          legalPhone: '',
          longitude: '',
          merchantId: '',
          serverPhone: '',
          status: '',
          storeAddressDetail: '',
          storeAddressProvince: '',
          storeHead: '',
          storeName: '',
          storeType: '',
        },
        isshop: true,
        formLabelWidth: '200px',
        createTimeStart: '',
        createTimeEnd: '',
        refundReason: '',
        auditTime: '',
        auditYears: '',
        isshow: true,
        tableDataLoading: true,
        dialogFormVisible: false,
        dialogFormVisible1: false,
        tableData: [],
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
      // select自动选择
      selectTrigger() {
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
      handleAvatarSuccess(file) {
        this.form.storeImg = file.data;
      },
      handleAvatarSuccess1(file) {
        this.storeImg = file.data;
      },
      // 商户订单跳转
      orderMerch(row) {
        this.$router.push({
          path: '/orderMerchant',
          query: {
            merchantId: row.merchantId
          }
        });
      },
      // 门店跳转
      Storelist(row) {
        this.$router.push({
          path: '/Storelist',
          query: {
            merchantId: row.merchantId
          }
        });
      },
      // 添加商户
      addmerch() {
        this.dialogFormVisible1 = true
      },
      // 添加商户
      releasNoticeTo() {
        if (this.storeImg == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请上传商户图像',
            type: 'warning'
          });
          return
        }
        if (this.storeName == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商户名称',
            type: 'warning'
          });
          return
        }
        if (this.legal == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入负责人',
            type: 'warning'
          });
          return
        }
        if (this.legalPhone == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入负责人电话',
            type: 'warning'
          });
          return
        }
        this.$http({
          url: this.$http.adornUrl('merchant/insert'),
          method: 'post',
          data: this.$http.adornData({
            'storeName': this.storeName,
            'serverPhone': this.serverPhone,
            'legal': this.legal,
            'legalPhone': this.legalPhone,
            'storeImg': this.storeImg,
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: '添加成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.storeName = ''
                this.dialogFormVisible1 = false
                this.dataSelect()
              }
            })
          } else {
            this.$message.error(data.msg)
          }
        })
      },
      // 修改商户
      orderAmend(row) {
        this.dialogFormVisible = true
        this.form.auditTime = row.auditTime
        this.form.merchantId = row.merchantId
        this.form.auditYears = row.auditYears
        this.form.companyAddressCity = row.companyAddressCity
        this.form.companyAddressDetail = row.companyAddressDetail
        this.form.companyAddressDistrict = row.companyAddressDistrict
        this.form.companyAddressProvince = row.companyAddressProvince
        this.form.companyCode = row.companyCode
        this.form.companyLicenseImg = row.companyLicenseImg
        this.form.companyName = row.companyName
        this.form.companyTerm = row.companyTerm
        this.form.createTime = row.createTime
        this.form.idCardImg1 = row.idCardImg1
        this.form.idCardImg2 = row.idCardImg2
        this.form.idCardImg3 = row.idCardImg3
        this.form.storeImg = row.storeImg
        this.form.idCardNumber = row.idCardNumber
        this.form.idCardType = row.idCardType
        this.form.idCardValidTimeEnd = row.idCardValidTimeEnd
        this.form.idCardValidTimeStart = row.idCardValidTimeStart
        this.form.latitude = row.latitude
        this.form.legal = row.legal
        this.form.legalPhone = row.legalPhone
        this.form.longitude = row.longitude
        this.form.merchantId = row.merchantId
        this.form.serverPhone = row.serverPhone
        this.form.status = row.status
        this.form.storeAddressDetail = row.storeAddressDetail
        this.form.storeAddressProvince = row.storeAddressProvince
        this.form.storeHead = row.storeHead
        this.form.storeName = row.storeName
        this.form.storeType = row.storeType
      },
      // 修改商户
      disposeNoticeTo() {
        if (this.form.storeImg == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请上传商户图像',
            type: 'warning'
          });
          return
        }
        if (this.form.storeName == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商户名称',
            type: 'warning'
          });
          return
        }
        if (this.form.legal == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入负责人',
            type: 'warning'
          });
          return
        }
        if (this.form.legalPhone == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入负责人电话',
            type: 'warning'
          });
          return
        }
        this.$http({
          url: this.$http.adornUrl('merchant/updateById'),
          method: 'post',
          data: this.$http.adornData({
            'storeName': this.form.storeName,
            'serverPhone': this.form.serverPhone,
            'auditTime': this.form.auditTime,
            'legal': this.form.legal,
            'merchantId': this.form.merchantId,
            'legalPhone': this.form.legalPhone,
            'storeAddressCity': this.form.storeAddressCity,
            'storeAddressDistrict': this.form.storeAddressDistrict,
            'storeAddressDetail': this.form.storeAddressDetail,
            'companyName': this.form.companyName,
            'companyCode': this.form.companyCode,
            'storeHead': this.form.storeHead,
            'storeImg': this.form.storeImg,
            'idCardNumber': this.form.idCardNumber,
            'companyAddressProvince': this.form.companyAddressProvince,
            'companyAddressCity': this.form.companyAddressCity,
            'companyAddressDistrict': this.form.companyAddressDistrict,
            'companyAddressDetail': this.form.companyAddressDetail,
            'companyTerm': this.form.companyTerm,
            'companyLicenseImg': this.form.companyLicenseImg,
            'idCardValidTimeStart': this.form.idCardValidTimeStart,
            'idCardValidTimeEnd': this.form.idCardValidTimeEnd,
            'idCardImg1': this.form.idCardImg1,
            'idCardImg2': this.form.idCardImg2,
            'idCardImg3': this.form.idCardImg3,
            'storeType': this.form.storeType,
            'idCardType': this.form.idCardType,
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
                this.dialogFormVisible = false
                this.dataSelect()
              }
            })
          }
        })
      },
      // 删除商户
      deleteuser(row) {
        this.status = 2
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(
              `merchant/updateStatusById/${row.merchantId}/${this.status}`),
            method: 'post',
            params: this.$http.adornData({})
          }).then(({
            data
          }) => {
            if (data.code == 0) {
              this.$message({
                message: '删除成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            } else {
              this.$message({
                message: data.msg,
                type: 'error',
                duration: 3500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            }

          })
        })
      },
      // 获取数据列表
      dataSelect() {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('merchant/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.limit,
            'storeName': this.storeName
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.tableData = returnData
        })
      }
    },
    mounted() {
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

  .nf-table-avatar {
    width: 50px;
    height: 50px;
    object-fit: cover;
    border-radius: 4px;
    vertical-align: middle;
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
