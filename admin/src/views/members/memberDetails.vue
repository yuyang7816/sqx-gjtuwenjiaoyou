<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">会员管理</span>
			<h2 class="nf-page-hero__title">会员配置</h2>
			<p class="nf-page-hero__desc">管理会员套餐名称、价格、月数与启用状态，支持新增、编辑与删除操作</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-setting"></i>
				<span>快捷操作</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('memberDetails:add')" @click="addNotice">添加会员</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="configData.records">
				<el-table-column prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="vipName" label="会员名称">
				</el-table-column>
				<el-table-column prop="money" label="会员价格">
				</el-table-column>
				<el-table-column prop="vipMonthCount" label="月数" width="150">
				</el-table-column>
				<el-table-column prop="sort" label="排序" width="150">
				</el-table-column>
				<el-table-column prop="isEnable" label="是否启用" width="150">
					<template slot-scope="scope">
						<span class="nf-text-success" v-if="scope.row.isEnable == 1">是</span>
						<span class="nf-text-muted" v-if="scope.row.isEnable == 0">否</span>
					</template>
				</el-table-column>

				<el-table-column label="操作" fixed='right' width="200">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('memberDetails:update')"
							@click="amendone(scope.row)">编辑
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('memberDetails:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[5, 10, 15, 20]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="configData.total">
				</el-pagination>
			</div>
		</div>

		<el-dialog title="添加会员" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">是否启用：</span>
				<el-radio-group v-model="isEnable">
					<el-radio :label="0">否</el-radio>
					<el-radio :label="1">是</el-radio>
				</el-radio-group>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">会员名称：</span>
				<el-input style="width:50%;" v-model="vipName" placeholder="请输入会员名称"></el-input>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">会员价格：</span>
				<el-input style="width:50%;" v-model="money" type="number" placeholder="请输入会员价格" min="0"
					onkeyup="value=value.replace(/^\D*(\d*(?:\.\d{0,2})?).*$/g, '$1')"></el-input>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">月数：</span>
				<el-input style="width:50%;" v-model="vipMonthCount" type="number" placeholder="请输入月数"
					min="0"></el-input>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" type="number" placeholder="请输入排序" min="0"></el-input>
			</div>



			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="releasNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 修改配置弹框 -->
		<el-dialog title="编辑会员配置" :visible.sync="dialogFormVisible1" center>
			<el-form :model="form">
				<el-form-item label="是否启用：" :label-width="formLabelWidth">
					<el-radio-group v-model="form.isEnable">
						<el-radio :label="0">否</el-radio>
						<el-radio :label="1">是</el-radio>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="会员名称：" :label-width="formLabelWidth">
					<el-input v-model="form.vipName" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="会员价格：" :label-width="formLabelWidth">
					<el-input v-model="form.money" type="number" style="width:65%;" min="0"
						onkeyup="value=value.replace(/^\D*(\d*(?:\.\d{0,2})?).*$/g, '$1')"></el-input>
				</el-form-item>
				<el-form-item label="月数：" :label-width="formLabelWidth">
					<el-input v-model="form.vipMonthCount" style="width:65%;" type="number" min="0"></el-input>
				</el-form-item>
				<el-form-item label="排序：" :label-width="formLabelWidth">
					<el-input v-model="form.sort" style="width:65%;" type="number" min="0"></el-input>
				</el-form-item>

			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible1 = false">取 消</el-button>
				<el-button type="primary" @click="amendoneNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				size: 10,
				page: 1,
				tableDataLoading: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				
				vipName: '',
				money: '',
				vipMonthCount: '',
				sort: '',
				isEnable: 0,
				formLabelWidth: '200px',
				configData: {},
				form: {
					id: '',
					vipName: '',
					money: 0.00,
					vipMonthCount: '',
					isEnable: 0,
					sort: '',
				},
			}
		},
		methods: {
			deletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/vipDetails/deleteVipDetails'),
						method: 'post',
						params: this.$http.adornParams({
							'id': row.id
						})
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
							this.$message.error(data.msg)
						}

					})
				}).catch(() => {})
			},
			handleSizeChange(val) {
				this.size = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},

			addNotice() {
				this.vipName = ''
				this.money = ''
				this.vipMonthCount = ''
				this.isEnable = 0
				this.sort = ''
				this.dialogFormVisible = true
			},
			//添加会员配置
			releasNoticeTo() {

				if (this.vipName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入会员名称',
						type: 'warning'
					});
					return
				}

				if (this.money == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入会员价格',
						type: 'warning'
					});
					return
				}
				if (this.vipMonthCount === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入月数',
						type: 'warning'
					});
					return
				}
				if (this.sort === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入排序',
						type: 'warning'
					});
					return
				}

				this.$http({
					url: this.$http.adornUrl('admin/vipDetails/saveVipDetails'),
					method: 'post',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'vipName': this.vipName,
						'money': this.money,
						'vipMonthCount': this.vipMonthCount,
						'isEnable': this.isEnable,
						'sort': this.sort,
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
						this.$message.error(data.msg)
					}

				})
			},
			// 修改配置弹框
			amendone(rows) {
				this.dialogFormVisible1 = true
				this.form.id = rows.id
				this.form.vipName = rows.vipName
				this.form.money = rows.money
				this.form.vipMonthCount = rows.vipMonthCount
				this.form.sort = rows.sort
				this.form.isEnable = rows.isEnable

			},
			// 修改配置
			amendoneNoticeTo() {

				if (this.form.vipName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入会员名称',
						type: 'warning'
					});
					return
				}
				if (this.form.money == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入会员价格',
						type: 'warning'
					});
					return
				}

				if (this.form.vipMonthCount === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入月数',
						type: 'warning'
					});
					return
				}
				if (this.form.sort === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入排序',
						type: 'warning'
					});
					return
				}


				this.$http({
					url: this.$http.adornUrl('admin/vipDetails/saveVipDetails'),
					method: 'post',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'id': this.form.id,
						'vipName': this.form.vipName,
						'money': this.form.money,
						'vipMonthCount': this.form.vipMonthCount,
						'isEnable': this.form.isEnable,
						'sort': this.form.sort,
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.dialogFormVisible1 = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					} else {
						this.$message.error(data.msg)
					}
				})
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				let page = this.page
				this.$http({
					url: this.$http.adornUrl('admin/vipDetails/getVipDetailsList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'limit': this.size,
						'vipName': '',
						'isEnable': '',
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.configData = returnData
				})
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

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-text-success {
		color: #13ce66;
	}

	.nf-text-muted {
		color: #999;
	}
</style>
