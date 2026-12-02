<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">陪玩管理</span>
      <h2 class="nf-page-hero__title">任务投诉</h2>
      <p class="nf-page-hero__desc">查看与处理用户任务投诉，支持按投诉内容筛选，审核后可下架或保留任务</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="投诉内容">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入投诉内容"
            v-model="content"></el-input>
        </el-form-item>
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh" @click="cleans">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="nf-table-card">
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column fixed prop="id" label="id" width="80">
        </el-table-column>
        <el-table-column prop="nickName" label="用户昵称" width="150">
          <template slot-scope="scope">
            <span class="nf-link-name" @click="updates(scope.row)">
              {{ scope.row.nickName ? scope.row.nickName : '未绑定' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题">
        </el-table-column>
        <el-table-column prop="picture" label="截图">
          <template slot-scope="scope">
            <span v-if="scope.row.picture == null || scope.row.picture == ''" class="nf-muted-text">暂无图片</span>
            <div v-else-if="scope.row.picture.includes(',')" class="nf-img-grid">
              <div v-for="item in scope.row.picture.split(',')" :key="item" class="nf-img-cell">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img class="nf-img-thumb" :src="item" alt="" slot="reference">
                  <img class="nf-img-preview" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else>
              <el-popover placement="top-start" title="" trigger="hover">
                <img class="nf-img-thumb" :src="scope.row.picture" alt="" slot="reference">
                <img class="nf-img-preview" :src="scope.row.picture" alt="">
              </el-popover>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="投诉内容">
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
        </el-table-column>
        <el-table-column fixed="right" prop="state" label="状态" width="100">
          <template slot-scope="scope">
            <span class="nf-status nf-status--pending" v-if="scope.row.state === 1">待审核</span>
            <span class="nf-status nf-status--done" v-if="scope.row.state === 2">已审核</span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="complainDetails(scope.row)">详情/处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-pagination-wrap">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>

    <!-- 任务投诉 -->
    <el-dialog title="任务投诉详情" :visible.sync="dialogFormVisible" center>
      <el-form :model="form">
        <el-form-item label="投诉内容：" :label-width="formLabelWidth">
          <span>{{ form.content }}</span>
        </el-form-item>
        <el-form-item label="投诉截图：" :label-width="formLabelWidth">
          <div class="nf-dialog-img-grid">
            <div v-for="(item, index) of imgs" :key="index" class="nf-dialog-img-item">
              <img :src="item" class="avatar nf-dialog-img" />
            </div>
          </div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer" v-if="form.state == 1">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="amendNoticeTo()">处 理</el-button>
      </div>
    </el-dialog>
    <!-- 处理任务 -->
    <el-dialog title="处理任务" :visible.sync="dialogFormVisible1" center>
      <div class="nf-dialog-row">
        <span class="nf-dialog-label">任务状态：</span>
        <el-radio-group v-model="state">
          <el-radio :label="2">下架</el-radio>
          <el-radio :label="3">不下架</el-radio>
        </el-radio-group>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible1 = false">取 消</el-button>
        <el-button type="primary" @click="complainTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
	export default {
	    data() {
	      return {
				limit:10,
				page:1,
				userId:'',
				content:'',
				form:{
					id:'',
					content:'',
					picture:'',
					state:''
				},
				state:'',
				imgs:[],
				formLabelWidth:'200px',
				activeName: 'first',
				tableDataLoading:false,
				dialogFormVisible:false,
				dialogFormVisible1:false,
				tableData:[],
			}
		},
		methods: {
			handleSizeChange(val) {
				this.limit = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			// 用户详情跳转
			updates (row) {
			  this.$router.push({path: '/userDetail', query: {userId: row.userId}})
			},
			//删除任务投诉
			deleteStair(row){
				let delid = row.id
				this.$confirm(`确定删除此条信息?`, '提示', {
				  confirmButtonText: '确定',
				  cancelButtonText: '取消',
				  type: 'warning'
				}).then(() => {
				  this.$http({
				    url: this.$http.adornUrl(`helpClassify/deleteClassifyById/?id=${delid}`),
				    method: 'post',
				    data: this.$http.adornData({
				    })
				  }).then(({data}) => {
				  this.$message({
				    message: '删除成功',
				    type: 'success',
				    duration: 1500,
				    onClose: () => {
				  	this.name = '';
				      this.classifySelect()
				    }
				  })
				  })
				}).catch(() => {})
			},
			// 查询
			select(){
				this.dataSelect()
			},
			// 重置
			cleans(){
				this.content = ''
				this.dataSelect()
			},
			complainDetails(row){
				this.form.id = row.id
				this.form.content =row.content
				this.form.picture =row.picture
				this.form.state = row.state
				let imgs = this.form.picture.split(',')
				this.imgs = imgs;
				this.dialogFormVisible = true
			},
			// 处理
			amendNoticeTo(){
				this.dialogFormVisible1 = true
			},
			// 处理投诉
			complainTo(){
				if (this.state == '') {
				    this.$notify({
				        title: '提示',
				        duration: 1800,
				        message: '请选择任务状态',
				        type: 'warning'
				    });
				    return
				}
				this.$http({
					url: this.$http.adornUrl(`/helpComplaint/solveHelpComplaint/${this.form.id}/${this.state}`),
					method: 'post',
					data: this.$http.adornData({
					})
				}).then(({data}) => {
					if(data.code == 0){
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
							this.dialogFormVisible = false
							 this.dialogFormVisible1 = false	
							 this.dataSelect()
							}
						})
					}
				})
			},
			// 获取任务投诉列表
			dataSelect () {
			  this.tableDataLoading = true
			  this.$http({
				url: this.$http.adornUrl('helpComplaint/selectHelpComplaintList'),
				method: 'get',
				params: this.$http.adornParams({
					'page':this.page,
					'limit':this.limit,
					'userId':this.userId,
					'content':this.content
				})
			  }).then(({data}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
			  })
			}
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

	.nf-filter-input {
		width: 200px;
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

	.nf-link-name {
		color: var(--nf-brand, #ff56b6);
		cursor: pointer;
	}

	.nf-link-name:hover {
		color: var(--nf-brand-deep, #ff23a0);
	}

	.nf-status {
		font-size: 13px;
	}

	.nf-status--pending {
		color: #e6a23c;
	}

	.nf-status--done {
		color: #909399;
	}

	.nf-muted-text {
		font-size: 13px;
		color: var(--nf-text-secondary, #909399);
	}

	.nf-img-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
	}

	.nf-img-cell {
		display: inline-block;
	}

	.nf-img-thumb {
		width: 50px;
		height: 50px;
		object-fit: cover;
		border-radius: 4px;
	}

	.nf-img-preview {
		width: 200px;
		height: 200px;
		object-fit: cover;
	}

	.nf-dialog-img-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
	}

	.nf-dialog-img {
		width: 148px;
		height: 148px;
		object-fit: cover;
		border-radius: 6px;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-dialog-row {
		margin-bottom: 10px;
	}

	.nf-dialog-label {
		width: 200px;
		display: inline-block;
		text-align: right;
		margin-right: 8px;
	}
</style>
