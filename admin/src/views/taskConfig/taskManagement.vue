<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">任务管理</span>
			<h2 class="nf-page-hero__title">任务管理</h2>
			<p class="nf-page-hero__desc">管理自动任务发布与执行配置，支持按任务类型、状态筛选及修改执行参数</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="shauxin">
				<el-form-item label="任务类型">
					<el-select v-model="missionTypeT" placeholder="请选择任务类型" style="width:150px;" @change="shauxin()">
						<el-option v-for="item in statusList" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="任务状态">
					<el-select v-model="missionStatusT" placeholder="请选择任务状态" style="width:150px;" @change="shauxin()">
						<el-option v-for="item in missionList" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<!-- <el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('autonymType:add')" @click="addNotice">添加</el-button> -->
					<el-button size="mini" type="primary" icon="el-icon-search" @click="shauxin">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="clear">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="payClassifyId" label="编号" width="50">
					<template slot-scope="scope">
						{{scope.$index+1}}
					</template>
				</el-table-column>
				<el-table-column prop="id" label="ID" width="160">
				</el-table-column>
				<el-table-column prop="missionType" label="任务类型" fixed>
					<template slot-scope="scope">
						<div v-if="scope.row.missionType==1">动态发布</div>
						<div v-else-if="scope.row.missionType==2">评论发布</div>
						<div v-else-if="scope.row.missionType==3">点赞</div>
						<div v-else-if="scope.row.missionType==4">浏览</div>
						<div v-else-if="scope.row.missionType==5">关注</div>
					</template>
				</el-table-column>
				<el-table-column prop="executeTime" label="发布时间">
				</el-table-column>
				<el-table-column prop="createBy" label="创建人">
				</el-table-column>
				<el-table-column prop="timeIntervalMax" label="最大时间间隔(分钟)">
				</el-table-column>
				<el-table-column prop="timeIntervalMin" label="最小间隔时间(分钟)">
				</el-table-column>
				<el-table-column prop="minCount" label="自动点赞/浏览最少数量">
				</el-table-column>
				<el-table-column prop="maxCount" label="自动点赞/浏览最大数量">
				</el-table-column>
				<el-table-column prop="remark" label="备注" width="300">
				</el-table-column>
				<el-table-column prop="missionStatus" label="任务状态">
					<template slot-scope="scope">
						<div v-if="scope.row.missionStatus==0">待完成</div>
						<div v-else-if="scope.row.missionStatus==1">完成</div>
					</template>
				</el-table-column>
				<el-table-column prop="executeStatus" label="执行状态">
					<template slot-scope="scope">
						<div v-if="scope.row.executeStatus==0">不执行</div>
						<div v-else-if="scope.row.executeStatus==1">执行</div>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间">
				</el-table-column>
				<el-table-column label="操作" width="100" fixed="right">
					<template slot-scope="scope">
						<div class="nf-table-actions">
							<el-button size="mini" type="primary" :disabled="!isAuth('autonymType:update')"
								@click="amendBanner(scope.row)">修改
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

		<el-dialog :title="title" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;" v-if="missionType==1">
				<span style="width: 200px;display: inline-block;text-align: right;">执行时间：</span>
				<el-input style="width:50%;" v-model="executeTime" placeholder="请输入执行时间"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="missionType!=1">
				<span style="width: 200px;display: inline-block;text-align: right;">最大时间间隔(分钟)：</span>
				<el-input style="width:50%;" v-model="timeIntervalMax" placeholder="请输入最大时间间隔(分钟)"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="missionType==2">
				<span style="width: 200px;display: inline-block;text-align: right;">最小时间间隔(分钟)：</span>
				<el-input style="width:50%;" v-model="timeIntervalMin" placeholder="请输入最小时间间隔(分钟)"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="missionType==3||missionType==4">
				<span style="width: 200px;display: inline-block;text-align: right;">自动点赞/浏览最少数量：</span>
				<el-input style="width:50%;" v-model="minCount" placeholder="请输入自动点赞/浏览最少数量"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="missionType==3||missionType==4">
				<span style="width: 200px;display: inline-block;text-align: right;">自动点赞/浏览最大数量：</span>
				<el-input style="width:50%;" v-model="maxCount" placeholder="请输入自动点赞/浏览最大数量"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">备注：</span>
				<el-input style="width:50%;" v-model="remark" placeholder="请输入备注"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">执行状态：</span>
				<el-radio-group v-model="executeStatus">
					<el-radio :label="1">执行</el-radio>
					<el-radio :label="0">不执行</el-radio>
				</el-radio-group>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="addNoticeTo()">确 定</el-button>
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
				tableData: [],
				typeName: '',
        remark:'',
				typeImg: '',

				sort: '',
				title: '添加',
        id: '',
        executeTime: '', //执行时间
        remark: '', //备注
		timeIntervalMin:'',
        timeIntervalMax: '', //任务执行间隔（动态发布多长时间后进行自动评论点赞等）
        minCount: '', //自动点赞/浏览数量 下限
        maxCount: '', //自动点赞/浏览数量 上限
        executeStatus: 1, //执行状态 0 不执行 1执行
        missionType:1,
        missionStatusT:'',
        missionList:[
          {
              value: '',
              label: '全部'
            },
            {
              value: 0,
              label: '待完成'
            },
            {
              value: 1,
              label: '完成'
            },
        ],
        missionTypeT:'',
        statusList: [{
            value: '',
            label: '全部'
          },
          {
            value: 1,
            label: '动态发布'
          },
          {
            value: 2,
            label: '评论发布'
          },
          {
            value: 3,
            label: '点赞'
          },
          {
            value: 4,
            label: '浏览'
          },
          {
            value: 5,
            label: '关注'
          },
        ],

			}
		},
		methods: {
      shauxin(){
        this.page = 1
        this.dataSelect()
      },
      clear(){
        this.missionTypeT = ''
        this.missionStatusT = ''
        this.page = 1
        this.dataSelect()
      },
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('autoTask/page'),
					method: 'post',
          data: this.$http.adornData({
					// params: this.$http.adornParams({
						'pageNum': this.page,
						'pageSize': this.limit,
            'missionType':this.missionTypeT,
            'missionStatus':this.missionStatusT,
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						console.log('----', data)
						this.tableDataLoading = false
						let returnData = data.data;
						this.tableData = returnData;
					}

				})
			},
			//上传成功
			handleAvatarSuccess(file) {
				this.typeImg = file.data
			},
			addNotice() {
        this.id =  ''
        this.remark =  ''
        this.executeTime =  ''
        this.timeIntervalMax = ''
        this.timeIntervalMin =  ''
        this.minCount =  ''
        this.maxCount =  ''
        this.executeStatus =  ''
        this.missionType = 1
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
				// if (this.typeName == '') {
				// 	this.$notify({
				// 		title: '提示',
				// 		duration: 1800,
				// 		message: '请输入类型名称',
				// 		type: 'warning'
				// 	});
				// 	return
				// }
				// if (this.remark == '') {
				// 	this.$notify({
				// 		title: '提示',
				// 		duration: 1800,
				// 		message: '请输入备注',
				// 		type: 'warning'
				// 	});
				// 	return
				// }

				this.$http({
					url: this.$http.adornUrl('autoTask/edit'),
					method: 'post',
					data: this.$http.adornData({
						'id': this.id,
						'executeTime': this.executeTime,
						'remark': this.remark,
						'timeIntervalMax': this.timeIntervalMax,
						'timeIntervalMin':this.timeIntervalMin,
						'minCount': this.minCount,
						'maxCount': this.maxCount,
						'executeStatus': this.executeStatus,
						'missionType':this.missionType,
					})
				}).then(({
					data
				}) => {
					this.dialogFormVisible = false
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {

							this.dataSelect()
						}
					})
				})
			},
			// 修改
			amendBanner(rows) {
				this.title = '修改'
        this.id =  rows.id
        this.remark =  rows.remark
        this.executeTime =  rows.executeTime
		this.timeIntervalMax = rows.timeIntervalMax
        this.timeIntervalMin =  rows.timeIntervalMin
        this.minCount =  rows.minCount
        this.maxCount =  rows.maxCount
        this.executeStatus =  rows.executeStatus
        this.missionType = rows.missionType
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
						url: this.$http.adornUrl(`/talentType/del/${delid}`),
						method: 'get',
						params: this.$http.adornParams({})
					}).then(({
						data
					}) => {
            if(data.code==0){
              this.$message({
              	message: '删除成功',
              	type: 'success',
              	duration: 1500,
              	onClose: () => {
              		this.dataSelect()
              	}
              })
            }else{
              this.$message({
              	message: data.msg,
              	type: 'warning',
              	duration: 1500,
              	onClose: () => {
              	}
              })
            }

					})
				}).catch(() => {})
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
