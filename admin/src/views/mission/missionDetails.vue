<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<a href="#" class="nf-back-link" @click.prevent="prev">
				<icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
				返回
			</a>
			<span class="nf-page-hero__badge">陪玩管理</span>
			<h2 class="nf-page-hero__title">派单详情</h2>
			<p class="nf-page-hero__desc">查看派单任务完整信息与接单明细，包含任务要求、状态、价格及接单人审核记录</p>
		</div>

		<div class="nf-info-card">
			<div class="nf-info-card__head">
				<i class="el-icon-document"></i>
				<span>任务信息</span>
			</div>
			<div class="nf-detail-grid">
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">用户名称</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.nickName }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">标题</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.title }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">任务要求</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.content }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">验证信息</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.verifyContent }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">打开内容</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.openContent }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">编号</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.id }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">数量</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.taskNum }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">接单数量</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.endNum }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">发布时间</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.createTime }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">截至时间</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.endTime }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">审核时间（按分）</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.auditTime }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">任务限时（按分）</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.restrictTime }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">状态</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">
						<span v-if="tableData.state == 0">待审核</span>
						<span v-if="tableData.state == 1">进行中</span>
						<span v-if="tableData.state == 2">已结束</span>
						<span v-if="tableData.state == 3">已拒绝</span>
						<span v-if="tableData.state == 4">已结算</span>
					</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">打开方式</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">
						<span v-if="tableData.openType == 1">链接打开</span>
						<span v-if="tableData.openType == 2">口令打开</span>
						<span v-if="tableData.openType == 3">扫码打开</span>
					</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">打开app分类</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.openApp }}</span>
				</div>
				<div class="nf-detail-item">
					<span class="nf-detail-item__label">价格(原价)</span>
					<span class="nf-detail-item__value nf-detail-item__value--text">{{ tableData.taskOriginalPrice }}</span>
				</div>
			</div>
		</div>

		<div class="nf-table-card">
			<div class="nf-table-card__head">
				<i class="el-icon-s-order"></i>
				<span>接单明细</span>
			</div>
			<el-table
				v-loading="tableDataLoading"
				:data="taskData.list">
				<el-table-column
					fixed
					prop="id"
					label="接单id">
				</el-table-column>
				<el-table-column
					prop="nickName"
					label="接单人名称"
					width="150">
				</el-table-column>
				<el-table-column
					prop="content"
					label="提交内容"
					width="150">
					<template slot-scope="scope">
						<span>{{ scope.row.content }}</span>
					</template>
				</el-table-column>
				<el-table-column
					prop="money"
					label="价格(接单时收取的价格)"
					width="180">
				</el-table-column>
				<el-table-column
					prop="zhiMoney"
					label="直属收益">
				</el-table-column>
				<el-table-column
					prop="feiMoney"
					label="非直属收益"
					width="150">
				</el-table-column>
				<el-table-column
					prop="pingMoney"
					label="平台收益">
				</el-table-column>
				<el-table-column
					prop="auditContent"
					label="拒绝原因"
					width="160">
				</el-table-column>
				<el-table-column
					prop="category"
					label="拒绝类型"
					width="160">
				</el-table-column>
				<el-table-column
					prop="createTime"
					label="创建时间"
					width="160">
				</el-table-column>
				<el-table-column
					prop="auditTime"
					label="审核时间"
					width="160">
				</el-table-column>
				<el-table-column
					fixed="right"
					prop="state"
					label="状态"
					width="100">
					<template slot-scope="scope">
						<span class="nf-text-accent" v-if="scope.row.state === 0">接单成功</span>
						<span class="nf-text-accent" v-if="scope.row.state === 1">提交待审核</span>
						<span class="nf-text-accent" v-if="scope.row.state === 2">审核成功</span>
						<span class="nf-text-accent" v-if="scope.row.state === 3">已拒绝</span>
						<span class="nf-text-accent" v-if="scope.row.state === 4">已维权</span>
						<span class="nf-text-accent" v-if="scope.row.state === 5">已放弃</span>
					</template>
				</el-table-column>
				<el-table-column
					fixed="right"
					label="操作">
					<template slot-scope="scope">
						<el-button
							size="mini"
							type="primary"
							@click="check(scope.$index, scope.row)">查看
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination
					@size-change="handleSizeChange"
					@current-change="handleCurrentChange"
					:page-sizes="[5, 10, 15, 20]"
					:page-size="limit"
					:current-page="page"
					layout="total,sizes, prev, pager, next,jumper"
					:total="taskData.totalCount">
				</el-pagination>
			</div>
		</div>

		<!-- 任务查看弹框 -->
		<el-dialog title="查看" :visible.sync="dialogFormVisible" center>
			<div v-for="(item, index) in helpTaskData" :key="index" class="nf-dialog-step">
				<span class="nf-dialog-step__title">步骤 {{ index + 1 }}</span>
				<p class="nf-dialog-step__label">验证图</p>
				<img :src="item.picture" alt="" class="nf-dialog-step__img">
			</div>
			<div v-if="helpTaskData == ''" class="nf-dialog-empty">暂无内容</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="dialogFormVisible = false">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
	    data() {
	        return {
				state:0,
				limit:5,
				page:1,
				dialogFormVisible:false,
				tableDataLoading:true,
				tableData:{},
			    taskData:[],
				helpTaskData:[]
	        }
	    },
	    methods: {
			// 返回上一级
			prev(){
				this.$router.back()
			},
			handleSizeChange(val) {
				this.limit = val;
				this.taskSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.taskSelect()
			},
			// 接单人查看
			check(index,rows){
				this.$http({
					url: this.$http.adornUrl('helpTask/selectSendOrderDetailsById'),
					method: 'get',
					params: this.$http.adornParams({
						'id':rows.id
					})
				}).then(({data}) => {
					if (data.code === 0) {
						let returnData = data.data;
						this.dialogFormVisible = true
						this.helpTaskData = returnData
					}
				})
				
			},
			// 获取数据列表
			dataSelect () {
				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl('helpTask/selectTakeOrderDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'id':id
					})
				}).then(({data}) => {
					if (data.code === 0) {
						let returnData = data.data;
						this.tableData = returnData;
					}
				})
			},
			// 获取数据列表
			taskSelect () {
				this.tableDataLoading = true
				let page = this.page-1
				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl('helpTask/selectSendOrderByTaskList'),
					method: 'get',
					params: this.$http.adornParams({
						'page':page,
						'limit':this.limit,
						'id':id
					})
				}).then(({data}) => {
					if (data.code === 0) {
						this.tableDataLoading = false
						let returnData = data.data;
						this.taskData = returnData;
					}
				})
			},
	    },
		mounted() {
			this.dataSelect()
			this.taskSelect()
		},
	}
</script>


<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-back-link {
		display: inline-flex;
		align-items: center;
		gap: 4px;
		margin-bottom: 12px;
		font-size: 14px;
		color: var(--nf-text-secondary, #909399);
		text-decoration: none;
	}

	.nf-back-link:hover {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-back-link__icon {
		width: 1.2em;
		height: 1.2em;
	}

	.nf-info-card {
		background: var(--nf-card-bg, #fff);
		border: 1px solid var(--nf-border, #E8EAED);
		border-radius: 8px;
		padding: 16px;
		margin-bottom: 12px;
		box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, .06));
	}

	.nf-info-card__head {
		display: flex;
		align-items: center;
		gap: 8px;
		margin-bottom: 12px;
		font-size: 14px;
		font-weight: 600;
		color: var(--nf-text-primary, #303133);
	}

	.nf-info-card__head i {
		color: var(--nf-brand, #ff56b6);
		font-size: 16px;
	}

	.nf-detail-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 12px;
	}

	.nf-detail-item {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		padding: 12px 16px;
		background: var(--nf-sidebar-bg-alt, #F7F8FA);
		border: 1px solid var(--nf-border, #E8EAED);
		border-radius: 6px;
		min-width: 0;
	}

	.nf-detail-item__label {
		font-size: 13px;
		color: var(--nf-text-regular, #606266);
		flex-shrink: 0;
		padding-right: 12px;
	}

	.nf-detail-item__value {
		font-size: 14px;
		font-weight: 500;
		color: var(--nf-text-primary, #303133);
		text-align: right;
		min-width: 0;
		word-break: break-all;
	}

	.nf-detail-item__value--text {
		font-weight: 400;
	}

	.nf-table-card__head {
		display: flex;
		align-items: center;
		gap: 8px;
		margin-bottom: 12px;
		font-size: 14px;
		font-weight: 600;
		color: var(--nf-text-primary, #303133);
	}

	.nf-table-card__head i {
		color: var(--nf-brand, #ff56b6);
		font-size: 16px;
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-text-accent {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-dialog-step {
		text-align: center;
		margin-bottom: 16px;
	}

	.nf-dialog-step__title {
		display: block;
		font-size: 14px;
		font-weight: 600;
		color: var(--nf-text-primary, #303133);
		margin-bottom: 8px;
	}

	.nf-dialog-step__label {
		margin: 0 0 8px;
		font-size: 13px;
		color: var(--nf-brand, #ff56b6);
	}

	.nf-dialog-step__img {
		width: 260px;
		height: 460px;
		object-fit: contain;
		border-radius: 6px;
		border: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-dialog-empty {
		text-align: center;
		padding: 24px;
		font-size: 13px;
		color: var(--nf-text-secondary, #909399);
	}
</style>
