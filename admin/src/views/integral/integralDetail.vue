<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<a href="#" class="nf-back-link" @click.prevent="prev">
				<icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
				返回
			</a>
			<span class="nf-page-hero__badge">积分管理</span>
			<h2 class="nf-page-hero__title">活动详情</h2>
			<p class="nf-page-hero__desc">查看积分推送活动的参与用户明细，包含昵称、活动名称、描述、金额与创建时间</p>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column prop="nickName" label="昵称" width="150">
					<template slot-scope="scope">
						<span class="nf-text-accent nf-link">{{scope.row.nickName ? scope.row.nickName : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="integralName" label="活动名称" width="150">
				</el-table-column>
				<el-table-column prop="describes" label="活动描述">
				</el-table-column>
				<el-table-column prop="money" label="活动金额">
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="160">
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				limit: 10,
				page: 1,
				tableDataLoading: true,
				tableData: []
			}
		},
		methods: {
			// 返回上一级
			prev() {
				this.$router.back()
			},
			// 详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				})
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			// 获取数据列表
			dataSelect() {
				let sendMoneyId = this.$route.query.sendMoneyId
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('integral/selectSendMoneyDetailsList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'sendMoneyId': sendMoneyId,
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

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-text-accent {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-link {
		cursor: pointer;
	}
</style>
