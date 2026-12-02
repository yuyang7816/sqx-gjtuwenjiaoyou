<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">任务管理</span>
      <h2 class="nf-page-hero__title">任务配置</h2>
      <p class="nf-page-hero__desc">管理每日任务与签到奖励配置，支持任务图片、门票数量及签到天数规则维护</p>
    </div>

    <div class="nf-filter-card" v-if="activeName === 'first'">
      <div class="nf-filter-card__head">
        <i class="el-icon-setting"></i>
        <span>快捷操作</span>
      </div>
      <el-form :inline="true" class="nf-filter-form">
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-plus"
            :disabled="!isAuth('taskConfig:add')" @click="addNotice">添加</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-filter-card" v-if="activeName === 'second'">
      <div class="nf-filter-card__head">
        <i class="el-icon-setting"></i>
        <span>快捷操作</span>
      </div>
      <el-form :inline="true" class="nf-filter-form">
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-plus"
            :disabled="!isAuth('taskConfig:add')" @click="addNoticeM">添加</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
      <el-tab-pane label="任务配置" name="first">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableData.list">
            <el-table-column fixed prop="id" label="编号" width="50">
              <template slot-scope="scope">
                {{scope.$index+1}}
              </template>
            </el-table-column>
            <el-table-column prop="missionImg" label="图片" width="200">
              <template slot-scope="scope">
                <div v-if="scope.row.missionImg">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img class="nf-avatar-thumb" :src="scope.row.missionImg" alt="" slot="reference">
                    <img style="width: 300px; height: auto" :src="scope.row.missionImg" alt="">
                  </el-popover>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="missionName" label="任务名称">
            </el-table-column>
            <el-table-column prop="tickets" label="门票数量">
            </el-table-column>
            <el-table-column prop="remark" label="备注">
            </el-table-column>
            <el-table-column prop="buttonDesc" label="按钮说明">
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间">
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template slot-scope="scope">
                <div class="nf-table-actions">
                  <el-button size="mini" type="primary" :disabled="!isAuth('taskConfig:update')"
                    @click="amendBanner(scope.row)">修改
                  </el-button>
                  <el-button size="mini" type="danger" :disabled="!isAuth('taskConfig:delete')"
                    @click="deletes(scope.row)">删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
              layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="签到配置" name="second">
        <div class="nf-table-card">
          <el-table v-loading="tableDataLoading" :data="tableDataM.list">
            <el-table-column fixed prop="id" label="编号" width="50">
              <template slot-scope="scope">
                {{scope.$index+1}}
              </template>
            </el-table-column>
            <el-table-column prop="signDay" label="签到天数">
            </el-table-column>
            <el-table-column prop="ticketNum" label="门票赠送数量">
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template slot-scope="scope">
                <div class="nf-table-actions">
                  <el-button size="mini" type="primary" :disabled="!isAuth('taskConfig:update')"
                    @click="amendBannerM(scope.row)">修改
                  </el-button>
                  <el-button size="mini" type="danger" :disabled="!isAuth('taskConfig:delete')"
                    @click="deletesM(scope.row)">删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-pagination-wrap">
            <el-pagination @size-change="handleSizeChangeM" @current-change="handleCurrentChangeM"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
              layout="total,sizes, prev, pager, next,jumper" :total="tableDataM.total">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="title" :visible.sync="dialogFormVisible" center>
      <div style="margin-bottom: 10px;display: flex;">
        <span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
        <div
          style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
          <el-upload class="avatar-uploader" v-model="missionImg"
            :action="$http.adornUrlUp('alioss/upload')" :show-file-list="false"
            :on-success="handleAvatarSuccess">
            <img v-if="missionImg" :src="missionImg" class="avatar"
              style="border-radius: 6px;width: 148px;height: 148px;" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </div>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">任务名称：</span>
        <el-input style="width:50%;" v-model="missionName" placeholder="请输入任务名称"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">门票数量：</span>
        <el-input style="width:50%;" v-model="tickets" placeholder="请输入门票数量"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">备注：</span>
        <el-input style="width:50%;" v-model="remark" placeholder="请输入备注"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">按钮说明：</span>
        <el-input style="width:50%;" v-model="buttonDesc" placeholder="请输入按钮说明"></el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="addNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog :title="title" :visible.sync="dialogFormVisibleM" center>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">签到天数：</span>
        <el-input style="width:50%;" v-model="missionName" placeholder="请输入签到天数"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">门票赠送数量：</span>
        <el-input style="width:50%;" v-model="tickets" placeholder="请输入门票赠送数量"></el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleM = false">取 消</el-button>
        <el-button type="primary" @click="addNoticeToM()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        page: 1,
        limit: 10,
        tableDataLoading: true,
        dialogFormVisible: false,
        dialogFormVisibleM:false,
        tableData: {},
        tableDataM:{},
        tickets: '',
        id: '',
        missionName: '',
        coinStatus: '',
        remark: '',
        title: '添加',
        activeName: 'first',
        buttonDesc:'',
        missionImg:'',
      }
    },
    methods: {
      handleClick(tab, event) {
      	this.page = 1
      	if (tab._props.label == '任务配置') {
      		this.dataSelect()
      	}
      	if (tab._props.label == '签到配置') {
      		this.dataSelectM()
      	}
        },
      // 获取数据列表
      dataSelect() {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('day/mission/query'),
          method: 'post',
          data: this.$http.adornData({
            'pageNum': this.page,
            'pageSize': this.limit
          })
        }).then(({
          data
        }) => {
          if (data && data.code === 0) {
            console.log('会员列表', data)
            this.tableDataLoading = false
            let returnData = data.data;
            this.tableData = returnData;
          }

        })
      },
      //上传成功
      handleAvatarSuccess(file) {
        this.memberImg = file.data
      },
      addNotice() {
        this.missionName = ''
        this.buttonDesc = ''
        this.missionImg = ''


        this.id = ''
        this.tickets = ''
        this.coinStatus = 1
        this.remark = ''
        this.title = '添加'
        this.dialogFormVisible = true
      },
      handleCurrentChange(val) {
        this.page = val
        this.dataSelect()
      },
      handleSizeChange(val) {
        this.limit = val
        this.dataSelect()
      },
      // 添加banner图
      addNoticeTo() {
        if (this.missionName === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入任务名称',
            type: 'warning'
          });
          return
        }
        if (this.tickets === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入门票数量',
            type: 'warning'
          });
          return
        }
        if (this.missionImg == ''||this.missionImg==null) {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请上传图片',
            type: 'warning'
          });
          return
        }
        if (this.buttonDesc == ''||this.buttonDesc ==null) {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入按钮说明',
            type: 'warning'
          });
          return
        }

        // if (this.remark == '') {
        // 	this.$notify({
        // 		title: '提示',
        // 		duration: 1800,
        // 		message: '请输入备注',
        // 		type: 'warning'
        // 	});
        // 	return
        // }
        if (this.title == '添加') {
          var url = 'day/mission/insert'
        } else {
          var url = 'day/mission/edit'
        }
        this.$http({
          url: this.$http.adornUrl(url),
          method: 'post',
          data: this.$http.adornData({
            'missionName': this.missionName,
            'id': this.id,
            'tickets': this.tickets,
            'remark': this.remark,
            'buttonDesc': this.buttonDesc,
            'missionImg': this.missionImg,

          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.dialogFormVisible = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {

                this.dataSelect()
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
      // 修改
      amendBanner(rows) {
        this.id = rows.id
        this.missionName = rows.missionName
        this.tickets = rows.tickets
        this.coinStatus = rows.coinStatus
        this.remark = rows.remark
        this.missionImg = rows.missionImg
        this.buttonDesc = rows.buttonDesc

        this.title = '修改'
        this.dialogFormVisible = true
      },
      //删除一级
      deletes(row) {
        let delid = row.id
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`day/mission/del/${delid}`),
            method: 'post',
            params: this.$http.adornParams({})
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
                type: 'warning',
                duration: 1500,
                onClose: () => {}
              })
            }

          })
        }).catch(() => {})
      },
      dataSelectM() {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('signConfig/query'),
          method: 'post',
          data: this.$http.adornData({
            'pageNum': this.page,
            'pageSize': this.limit
          })
        }).then(({
          data
        }) => {
          if (data && data.code === 0) {
            console.log('会员列表', data)
            this.tableDataLoading = false
            let returnData = data.data;
            this.tableDataM = returnData;
          }

        })
      },
      addNoticeM() {
        this.missionName = ''
        this.id = ''
        this.tickets = ''
        this.title = '添加'
        this.dialogFormVisibleM = true
      },
      handleCurrentChangeM(val) {
        this.page = val
        this.dataSelectM()
      },
      handleSizeChangeM(val) {
        this.limit = val
        this.dataSelectM()
      },
      // 添加banner图
      addNoticeToM() {
        if (this.missionName === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入签到天数',
            type: 'warning'
          });
          return
        }
        if (this.tickets === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入门票赠送数量',
            type: 'warning'
          });
          return
        }
        // if (this.remark == '') {
        // 	this.$notify({
        // 		title: '提示',
        // 		duration: 1800,
        // 		message: '请输入备注',
        // 		type: 'warning'
        // 	});
        // 	return
        // }
        if (this.title == '添加') {
          var url = 'signConfig/saveOrEdit'
        } else {
          var url = 'signConfig/saveOrEdit'
        }
        this.$http({
          url: this.$http.adornUrl(url),
          method: 'post',
          data: this.$http.adornData({
            'signDay': this.missionName,
            'id': this.id,
            'ticketNum': this.tickets,
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.dialogFormVisibleM = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {

                this.dataSelectM()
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
      // 修改
      amendBannerM(rows) {
        this.id = rows.id
        this.missionName = rows.signDay
        this.tickets = rows.ticketNum
        this.title = '修改'
        this.dialogFormVisibleM = true
      },
      //删除
      deletesM(row) {
        let delid = row.id
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`signConfig/del/${delid}`),
            method: 'get',
            params: this.$http.adornParams({})
          }).then(({
            data
          }) => {
            if (data.code == 0) {
              this.$message({
                message: '删除成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelectM()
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
        }).catch(() => {})
      },
      //上传成功
      handleAvatarSuccess(file) {
      	this.missionImg = file.data
      },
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
