<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">团购管理</span>
      <h2 class="nf-page-hero__title">入驻申请</h2>
      <p class="nf-page-hero__desc">审核商家入驻申请，支持按手机号与商家名称筛选，对待处理申请进行通过或拒绝操作</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="手机号">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="legalPhone"></el-input>
        </el-form-item>
        <el-form-item label="商家名称">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="商家名称筛选"
            v-model="storeName"></el-input>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
      <el-tab-pane label="待处理" name="first">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableData.content">
            <el-table-column prop="id" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="storeName" label="商家名称" width="300">
            </el-table-column>
            <el-table-column prop="legal" label="负责人">
            </el-table-column>
            <el-table-column prop="legalPhone" label="手机号">
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template slot-scope="scope">
                <span class="nf-status nf-status--pending" v-if="scope.row.status == 1">待审核</span>
                <span class="nf-status nf-status--success" v-if="scope.row.status == 2">通过</span>
                <span class="nf-status nf-status--reject" v-if="scope.row.status == 3">拒绝</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间">
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template slot-scope="scope">
                <div class="nf-table-actions">
                  <el-button size="mini" type="primary" :disabled="!isAuth('merchantEnter:pass')"
                    @click="pass(scope.row)">通过
                  </el-button>
                  <el-button size="mini" type="primary" :disabled="!isAuth('merchantEnter:refuse')"
                    @click="refuse(scope.row)">拒绝
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[5, 10, 15, 20]" :page-size="size" :current-page="page" layout="total,sizes, prev, pager, next"
              :total="tableData.totalElements">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="已通过" name="thirdly">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableData.content">
            <el-table-column prop="id" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="storeName" label="商家名称" width="300">
            </el-table-column>
            <el-table-column prop="legal" label="负责人">
            </el-table-column>
            <el-table-column prop="legalPhone" label="手机号">
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template slot-scope="scope">
                <span class="nf-status nf-status--pending" v-if="scope.row.status == 1">待审核</span>
                <span class="nf-status nf-status--success" v-if="scope.row.status == 2">通过</span>
                <span class="nf-status nf-status--reject" v-if="scope.row.status == 3">拒绝</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间">
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[5, 10, 15, 20]" :page-size="size" :current-page="page" layout="total,sizes, prev, pager, next"
              :total="tableData.totalElements">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="已拒绝" name="second">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableData.content">
            <el-table-column prop="id" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="storeName" label="商家名称" width="300">
            </el-table-column>
            <el-table-column prop="legal" label="负责人">
            </el-table-column>
            <el-table-column prop="legalPhone" label="手机号">
            </el-table-column>
            <el-table-column prop="refundReason" label="拒绝理由">
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template slot-scope="scope">
                <span class="nf-status nf-status--pending" v-if="scope.row.status == 1">待审核</span>
                <span class="nf-status nf-status--success" v-if="scope.row.status == 2">通过</span>
                <span class="nf-status nf-status--reject" v-if="scope.row.status == 3">拒绝</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间">
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[5, 10, 15, 20]" :page-size="size" :current-page="page" layout="total,sizes, prev, pager, next"
              :total="tableData.totalElements">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
    <!-- 拒绝原因 -->
    <el-dialog title="拒绝原因" :visible.sync="dialogFormVisible" center width="480px">
      <div class="nf-dialog-row nf-dialog-row--textarea">
        <span class="nf-dialog-label">拒绝原因：</span>
        <el-input class="nf-dialog-input" type="textarea" :rows="4" v-model="refundReason" placeholder="请输入拒绝原因">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="refuseNoticeTo()">确 定</el-button>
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
        storeName: '',
        legalPhone: '',
        activeName: 'first',
        storeType: 0,
        status: 1,
        refuseid: '',
        info: {
          stockDate: this.getNowTime(), //日期
        },
        id: '',
        createTimeStart: '',
        createTimeEnd: '',
        refundReason: '',
        auditTime: '',
        auditYears: '',
        isshow: true,
        tableDataLoading: true,
        dialogFormVisible: false,
        tableData: [],
      }
    },
    methods: {
      //处理默认选中当前日期
      getNowTime() {
        var now = new Date();
        var year = now.getFullYear(); //得到年份
        var month = now.getMonth(); //得到月份
        var date = now.getDate(); //得到日期
        month = month + 1;
        month = month.toString().padStart(2, "0");
        date = date.toString().padStart(2, "0");
        var defaultDate = `${year}-${month}-${date}`;
        return defaultDate;
        this.$set(this.info, "stockDate", defaultDate);
      },
      handleSizeChange(val) {
        this.size = val
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val
        this.dataSelect()
      },
      handleClick(tab, event) {
        if (tab._props.label == '待处理') {
          this.status = 1
          this.size = 5
          this.page = 1
          this.dataSelect()
        }
        if (tab._props.label == '已通过') {
          this.size = 5
          this.page = 1
          this.status = 2
          this.dataSelect()
        }
        if (tab._props.label == '已拒绝') {
          this.size = 5
          this.page = 1
          this.status = 3
          this.dataSelect()
        }
      },
      // select自动选择
      selectTrigger() {
        this.dataSelect()
      },
      // 查询
      select() {
        this.dataSelect()
      },
      handleReset() {
        this.storeName = ''
        this.legalPhone = ''
        this.storeType = 0
        if (this.activeName === 'first') {
          this.status = 1
        } else if (this.activeName === 'thirdly') {
          this.status = 2
        } else {
          this.status = 3
        }
        this.dataSelect()
      },
      // 通过
      pass(row) {
        this.status = 2
        this.$http({
          url: this.$http.adornUrl('self/merchantApply/deal'),
          method: 'post',
          params: this.$http.adornParams({
            'id': row.id,
            'status': this.status,
            'refundReason': this.refundReason,
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.$message({
              message: '提交成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.status = 1
                this.dataSelect()
              }
            })
          }
        })
      },
      // 拒绝弹框
      refuse(row) {
        this.refuseid = row.id
        this.dialogFormVisible = true
      },
      // 拒绝弹框
      refuseNoticeTo() {
        if (this.refundReason == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入拒绝理由',
            type: 'warning'
          });
          return
        }
        this.status = 3
        this.$http({
          url: this.$http.adornUrl('self/merchantApply/deal'),
          method: 'post',
          params: this.$http.adornParams({
            'id': this.refuseid,
            'status': this.status,
            'refundReason': this.refundReason,
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.$message({
              message: '提交成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.status = 1
                this.dialogFormVisible = false
                this.dataSelect()
              }
            })
          }
        })
      },
      // 获取数据列表
      dataSelect() {
        let page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('self/merchantApply/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': page,
            'size': this.size,
            'storeName': this.storeName,
            'legalPhone': this.legalPhone,
            'storeType': this.storeType,
            'status': this.status,
            'createTimeStart': this.createTimeStart,
            'createTimeEnd': this.createTimeEnd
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
    width: 150px;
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

  .nf-table-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-table-actions .el-button {
    margin: 0 !important;
  }

  .nf-status {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    border-radius: 4px;
  }

  .nf-status--pending {
    color: var(--nf-brand, #ff56b6);
    background: var(--nf-brand-lite, #ffebf6);
  }

  .nf-status--success {
    color: #67c23a;
    background: #f0f9eb;
  }

  .nf-status--reject {
    color: #f56c6c;
    background: #fef0f0;
  }

  .nf-dialog-row {
    display: flex;
    align-items: flex-start;
    margin-bottom: 12px;
  }

  .nf-dialog-row--textarea {
    align-items: flex-start;
  }

  .nf-dialog-label {
    flex: 0 0 88px;
    padding-top: 8px;
    font-size: 14px;
    color: var(--nf-text-regular, #606266);
    text-align: right;
  }

  .nf-dialog-row--textarea .nf-dialog-label {
    padding-top: 6px;
  }

  .nf-dialog-input {
    flex: 1;
    min-width: 0;
  }
</style>
