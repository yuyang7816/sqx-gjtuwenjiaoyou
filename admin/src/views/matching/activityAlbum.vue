<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">活动匹配</span>
			<h2 class="nf-page-hero__title">活动相册</h2>
			<p class="nf-page-hero__desc">查看用户上传的活动相册图片，支持按昵称、手机号与活动名称筛选</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="minMoney"></el-input>
				</el-form-item>
				<el-form-item label="手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
						v-model="maxMoney"></el-input>
				</el-form-item>
				<el-form-item label="活动名称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入活动名称"
						v-model="couponName"></el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-refresh" @click="select">刷新</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column prop="activityPhotoId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="上传用户" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.userName" class="nf-link-name" @click="updatesvideo(scope.row.userId)">
							{{ scope.row.userName ? scope.row.userName : '未绑定' }}
						</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="手机号" width="120">
				</el-table-column>
				<el-table-column prop="activityName" label="活动名称" width="220">
				</el-table-column>
				<el-table-column prop="photo" label="上传图片">
					<template slot-scope="scope">
						<div v-if="scope.row.photo" class="nf-photo-list">
							<div v-for="(item, index) in scope.row.photo.split(',')" :key="index" class="nf-photo-item">
								<el-popover placement="top-start" title="" trigger="hover">
									<img class="nf-photo-thumb" :src="item" alt="" slot="reference">
									<img class="nf-photo-preview" :src="item" alt="">
								</el-popover>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="上传时间" width="160">
				</el-table-column>
				<el-table-column prop="createTime" fixed="right" label="操作" width="100">
					<template slot-scope="scope">
						<el-button size="mini" type="warning" :disabled="!isAuth('matching:delete')"
							@click="deleteOrder(scope.row)">删除</el-button>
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

		<!-- 任务拒绝弹框 -->
		<el-dialog title="任务拒绝" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">拒绝理由：</span>
				<el-input style="width:50%;" v-model="content" type="textarea" :rows="4" placeholder="请输入拒绝理由">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="refuseto()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				limit: 10,
				page: 1,
				content: '',
				status: '',
				statesnum: [{
						value: '',
						label: '全部'
					},
					{
						value: 0,
						label: '待审核'
					}, {
						value: 1,
						label: '审核成功'
					}, {
						value: 2,
						label: '拒绝'
					}
				],
				userName: '',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				tableData: {},
				checkBoxData: [], //多选框选择的值
				couponName: '',
				homeData1: [{
						id: 0,
						name: '全部'
					},
					{
						id: 1,
						name: '发起中'
					},
					{
						id: 2,
						name: '匹配成功'
					},
					{
						id: 3,
						name: '取消约玩'
					}
				],
				status: 0,
				maxMoney: '',
				minMoney: '',
				times: '',
				sex: 0, //1男 2女 不限0
				sexList: [{
						value: 0,
						label: '不限'
					},
					{
						value: 1,
						label: '男'
					}, {
						value: 2,
						label: '女'
					}
				],
				
			}
		},
		methods: {
			// 详情跳转
			updatesvideo(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}

			},
			
			handleSizeChange(val) {
				this.limit = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			
			// 查询
			select() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.couponName = ''
				this.userName = ''
				this.maxMoney = ''
				this.minMoney = ''
				this.dataSelect()
			},
			// 获取数据列表
			dataSelect() {
				// if(this.times){}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('activityPhoto/selectActivityPhotoList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userName': this.minMoney,
						'activityName': this.couponName,
						'phone':this.maxMoney,
						'activityId': ''
					})
					
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
				})
			},
			
			// 筛选信息
			animeDat2(state) {
				this.dataSelect()
			},
			
			cancelOrder(row, status) {
				let content = '确定取消此订单'

				this.$confirm(content, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('activityApply/cancelActivityApply'),
						method: 'post',
						params: this.$http.adornParams({
							'activityApplyId': row.activityApplyId
						})
					}).then(({
						data
					}) => {
						if(data.code==0){
							this.$message({
								message: '操作成功',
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
				})
			},
			// 删除
			deleteOrder(row){
				this.$confirm('确定删除此信息', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('activityPhoto/deleteActivityPhoto'),
						method: 'post',
						params: this.$http.adornParams({
							'activityPhotoId': row.activityPhotoId
						})
					}).then(({
						data
					}) => {
						if(data.code==0){
							this.$message({
								message: '操作成功',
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

	.nf-photo-list {
		display: flex;
		flex-wrap: wrap;
		gap: 4px;
	}

	.nf-photo-item {
		display: inline-block;
	}

	.nf-photo-thumb {
		width: 50px;
		height: 50px;
		object-fit: cover;
		border-radius: 4px;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-photo-preview {
		width: 300px;
		height: auto;
		max-width: 100%;
	}
</style>
