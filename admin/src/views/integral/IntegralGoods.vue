<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">积分管理</span>
			<h2 class="nf-page-hero__title">充值配置</h2>
			<p class="nf-page-hero__desc">管理金币充值套餐配置，支持设置售价、金币数量与备注，以及新增、编辑与删除操作</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-setting"></i>
				<span>快捷操作</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('IntegralGoods:add')" @click="addNotice">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="price" label="售价">
				</el-table-column>
				<el-table-column prop="coinValue" label="金币数量">
				</el-table-column>
				<el-table-column prop="remark" label="备注">
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="170">
				</el-table-column>
				<el-table-column prop="coinStatus" label="状态" width="100">
					<template slot-scope="scope">
						<span class="nf-text-success" v-if="scope.row.coinStatus==1">启用</span>
						<span class="nf-text-muted" v-if="scope.row.coinStatus==0">禁用</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('IntegralGoods:update')"
							@click="amendBanner(scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('IntegralGoods:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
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
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">金币数量：</span>
				<el-input style="width:50%;" v-model="coinValue" placeholder="请输入金币数量"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">售价：</span>
				<el-input style="width:50%;" v-model="price" placeholder="请输入售价"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">备注：</span>
				<el-input style="width:50%;" v-model="remark" placeholder="请输入备注"></el-input>
			</div>
			<!-- <div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
			</div> -->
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
				price: '',
				id: '',
				coinValue: '',
				coinStatus: '',
				remark: '',
				title: '添加'
			}
		},
		methods: {
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('coinType/query'),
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
        this.coinValue = ''
        this.id = ''
        this.price = ''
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
				if (this.coinValue === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入金币数量',
						type: 'warning'
					});
					return
				}
				if (this.price === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入售价',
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
					var url = 'coinType/insert'
				} else {
					var url = 'coinType/edit'
				}
				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					data: this.$http.adornData({
						'coinValue': this.coinValue,
						'id': this.id,
						'price': this.price,
						'coinStatus': this.coinStatus,
						'remark': this.remark,
					})
				}).then(({
					data
				}) => {
          if(data.code==0){
            this.dialogFormVisible = false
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
			},
			// 修改
			amendBanner(rows) {
				this.id = rows.id
				this.coinValue = rows.coinValue
				this.price = rows.price
				this.coinStatus = rows.coinStatus
				this.remark = rows.remark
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
						url: this.$http.adornUrl(`coinType/del/${delid}`),
						method: 'post',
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
