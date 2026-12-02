<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">国际化</span>
			<h2 class="nf-page-hero__title">语种配置</h2>
			<p class="nf-page-hero__desc">管理系统支持的语种类型，支持添加、修改、删除与启用状态切换，为国际化词条提供语言选项</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-s-operation"></i>
				<span>快捷操作</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-refresh" @click="select">刷新</el-button>
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('languagesConfig:add')" @click="add">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.records">
				<el-table-column fixed prop="languageId" label="编号" width="80"></el-table-column>
				<el-table-column prop="language" label="语种">
				</el-table-column>
				<el-table-column prop="remark" label="备注">
				</el-table-column>
				<el-table-column prop="sort" label="排序">
				</el-table-column>
				<el-table-column prop="isEnable" label="是否启用">
					<template slot-scope="scope">
						<el-switch v-model="scope.row.isEnable" @change="change(scope.row.isEnable,scope.row)"
							:active-value="openValue" :inactive-value="closeValue" active-color="#13ce66"
							inactive-color="#ff4949">
						</el-switch>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="180" align="center" fixed="right">
					<template slot-scope="scope">
						<div class="nf-table-actions">
							<el-button size="mini" type="primary"
								:disabled="!isAuth('languagesConfig:update')" @click="updata(scope.row)">修改
							</el-button>
							<el-button size="mini" type="danger" :disabled="!isAuth('languagesConfig:delete')"
								@click="deletes(scope.row)">删除</el-button>
						</div>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
				</el-pagination>
			</div>
		</div>

		<el-dialog title="添加" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">语种：</span>
				<el-input style="width:50%;" v-model="language" type="text" placeholder="请输入语种"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">备注：</span>
				<el-input style="width:50%;" v-model="remark" type="text" placeholder="请输入备注"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" type="number" :min="0" placeholder="请输入排序"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="vipAdd()">确 定</el-button>
			</div>
		</el-dialog>
		<el-dialog title="修改" :visible.sync="dialogFormVisible1" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">语种：</span>
				<el-input style="width:50%;" v-model="language" type="text" placeholder="请输入语种"></el-input>

			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">备注：</span>
				<el-input style="width:50%;" v-model="remark" type="text" placeholder="请输入备注"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" type="number" :min="0" placeholder="请输入排序"></el-input>
			</div>

			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible1 = false">取 消</el-button>
				<el-button type="primary" @click="vipUpdata()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>
<script>
	export default {
		data() {
			return {
				activeName: 'first',
				page: 1,
				limit: 10,
				classify: 1,
				languageId: '',
				language: '',
				remark: '',
				sort: '',
				isEnable: 1,
				openValue: 1,
				closeValue: 0,
				tableDataLoading: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				tableData: {},
			}
		},
		methods: {
			// 多选
			changeFun(val) {
				this.checkBoxData = val
			},
			// tabs切换
			handleClick(tab, event) {
				if (tab._props.label == '轮播图') {
					this.page = 1
					this.limit = 5
					this.classify = 1
					this.dataSelect()
				}
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			// 查询短剧列表
			select() {
				this.page = 1
				this.limit = 10
				this.dataSelect()
			},
			// 添加
			add() {
				this.language = ''
				this.remark = ''
				this.languageId = ''
				this.isEnable = 1
				this.sort = ''
				this.dialogFormVisible = true
			},
			updata(row) {
				this.language = row.language
				this.remark = row.remark
				this.languageId = row.languageId
				this.isEnable = row.isEnable
				this.sort = row.sort
				this.dialogFormVisible1 = true
			},
			vipAdd() {
				if (this.language == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入语种',
						type: 'warning'
					});
					return
				}
				if (this.remark == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入备注',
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
					url: this.$http.adornUrl('admin/languageType/saveLanguageType'),
					method: 'post',
					params: this.$http.adornParams({
						'language': this.language,
						'remark': this.remark,
						'isEnable': this.isEnable,
						'sort': this.sort,
					})
				}).then(({
					data
				}) => {

					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible = false
								this.language = ''
								this.remark = ''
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
			vipUpdata() {
				if (this.remark == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入备注',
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
					url: this.$http.adornUrl('admin/languageType/saveLanguageType'),
					method: 'post',
					params: this.$http.adornParams({
						'language': this.language,
						'remark': this.remark,
						'languageId': this.languageId,
						'isEnable': this.isEnable,
						'sort': this.sort,
					})
				}).then(({
					data
				}) => {

					if (data.code == 0) {
						this.dialogFormVisible1 = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.language = ''
								this.remark = ''
								this.languageId = ''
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
			// 删除banner图
			deletes(row) {
				let delid = row.languageId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(
							`admin/languageType/deleteLanguageType?languageId=${delid}`),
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
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('admin/languageType/getLanguageTypeList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableData = returnData
					}
				})
			},
			// 是否启用
			change(val, row) {
				this.$http({
					url: this.$http.adornUrl('admin/languageType/saveLanguageType'),
					method: 'post',
					params: this.$http.adornParams({
						'language': row.language,
						'remark': row.remark,
						'languageId': row.languageId,
						'isEnable': row.isEnable,
						'sort': row.sort,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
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
							onClose: () => {
								this.dataSelect()
							}
						})
					}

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
		text-align: right;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}

	.nf-table-actions {
		display: flex;
		flex-wrap: wrap;
		gap: 4px;
		justify-content: center;
	}

	.nf-table-actions .el-button {
		margin: 0 !important;
	}

	.customWidth {
		width: 80% !important;
	}
</style>
