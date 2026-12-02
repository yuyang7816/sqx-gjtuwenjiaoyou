<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">会员管理</span>
			<h2 class="nf-page-hero__title">次数配置</h2>
			<p class="nf-page-hero__desc">管理发布次数套餐的价格、排序与启用状态，支持新增、编辑与删除操作</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-setting"></i>
				<span>快捷操作</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('numberTimes:add')" @click="addNotice">添加
					</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="configData.records">
				<el-table-column prop="configId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="createCount" label="发布次数">
				</el-table-column>
				<el-table-column prop="money" label="价格">
				</el-table-column>
				<el-table-column prop="sort" label="排序" width="150">
				</el-table-column>
				<el-table-column prop="isEnable" label="是否开启" width="150">
					<template slot-scope="scope">
						<span class="nf-text-success" v-if="scope.row.isEnable == 1">是</span>
						<span class="nf-text-muted" v-if="scope.row.isEnable == 2">否</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed='right' width="200">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('numberTimes:update')"
							@click="amendone(scope.row)">编辑
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('numberTimes:delete')"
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

		<el-dialog title="添加次数配置" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">发布次数：</span>
				<el-input style="width:50%;" v-model="createCount" placeholder="请输入发布次数"></el-input>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">价格：</span>
				<el-input style="width:50%;" v-model="money" type="number" placeholder="请输入价格" min="0"
					onkeyup="value=value.replace(/^\D*(\d*(?:\.\d{0,2})?).*$/g, '$1')"></el-input>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" type="number" placeholder="请输入排序" min="0"></el-input>
			</div>
			<div style="margin-bottom: 20px;">
				<span style="width: 200px;display: inline-block;text-align: right;">是否开启：</span>
				<el-radio-group v-model="isEnable">
					<el-radio :label="1">是</el-radio>
					<el-radio :label="2">否</el-radio>
				</el-radio-group>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="releasNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 修改配置弹框 -->
		<el-dialog title="编辑次数配置" :visible.sync="dialogFormVisible1" center>
			<el-form :model="form">

				<el-form-item label="发布次数：" :label-width="formLabelWidth">
					<el-input v-model="form.createCount" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="价格：" :label-width="formLabelWidth">
					<el-input v-model="form.money" type="number" style="width:65%;" min="0"></el-input>
				</el-form-item>
				<el-form-item label="排序：" :label-width="formLabelWidth">
					<el-input v-model="form.sort" style="width:65%;" type="number" min="0"
						placeholder="请输入排序"></el-input>
				</el-form-item>
				<el-form-item label="是否开启：" :label-width="formLabelWidth">
					<el-radio-group v-model="form.isEnable">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="2">否</el-radio>
					</el-radio-group>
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
				totalnum: 0,
				totalnum2: 0,
				ids: '',
				content: '',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				dialogFormVisible2: false,
				dialogFormVisible3: false,
				memberGrade: '',
				createCount: '',
				money: '',
				sort: '',
				isEnable: 1,
				formLabelWidth: '200px',
				checkBoxData: [], //多选框选择的值
				tableData: [],
				configData: {},
				form: {
					id: '',
					createCount: '',
					money: 0.00,
					sort: 0,
					isEnable: 1,
				},
				form2: {
					picture: '',
				},
			}
		},
		methods: {
			changeInput() {
				var pattern = /^[1-9][1-9]*$/ // 正整数的正则表达式
				// 不符合正整数时
				if (!pattern.test(this.memberGrade)) {
					// input 框绑定的内容为空
					this.memberGrade = ''
				}
			},
			deletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('admin/createCountConfig/deleteCreateCountConfig'),
						method: 'post',
						params: this.$http.adornParams({
							'configId': row.configId
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
			},
			handleAvatarSuccess1(file) {
				this.memberIcon = file.data;
			},
			handleAvatarSuccess2(file) {
				this.memberImg = file.data;
			},
			handleAvatarSuccess3(file) {
				this.form.memberIcon = file.data;
			},
			handleAvatarSuccess4(file) {
				this.form.memberImg = file.data;
			},
			handleSizeChange(val) {
				this.size = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			// 图片预览
			lookMember(rows) {
				this.dialogFormVisible2 = true
				this.form2.picture = rows.picture
			},
			selectTrigger() {
				this.page = 1
				this.size = 5
				this.dataSelect()
			},
			addNotice() {
				this.dialogFormVisible = true
			},
			//添加会员配置
			releasNoticeTo() {

				if (this.createCount === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入发布次数',
						type: 'warning'
					});
					return
				}

				if (this.money === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入价格',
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
					url: this.$http.adornUrl('admin/createCountConfig/saveCreateCountConfig'),
					method: 'post',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'createCount': this.createCount,
						'money': this.money,
						'sort': this.sort,
						'isEnable': this.isEnable,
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
							this.createCount = ''
							this.money = ''
							this.sort = ''
							this.isEnable = 1
							this.dataSelect()
						}
					})
				})
			},
			// 修改配置弹框
			amendone(rows) {
				this.dialogFormVisible1 = true
				this.form.id = rows.configId
				this.form.createCount = rows.createCount
				this.form.money = rows.money
				this.form.sort = rows.sort
				this.form.isEnable = rows.isEnable

			},
			// 修改配置
			amendoneNoticeTo() {

				if (this.form.createCount === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入发布次数',
						type: 'warning'
					});
					return
				}
				if (this.form.money === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入价格',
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
					url: this.$http.adornUrl('admin/createCountConfig/saveCreateCountConfig'),
					method: 'post',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'configId': this.form.id,
						'createCount': this.form.createCount,
						'money': this.form.money,
						'sort': this.form.sort,
						'isEnable': this.form.isEnable,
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
					url: this.$http.adornUrl('admin/createCountConfig/getCreateCountConfigList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'limit': this.size,
						'isEnable': '',
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.configData = returnData
					this.totalnum2 = returnData.totalElements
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
