<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">交友管理</span>
			<h2 class="nf-page-hero__title">认证类型</h2>
			<p class="nf-page-hero__desc">管理达人/用户认证类型配置，维护类型名称、图标与备注，支持添加、修改与删除</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-s-operation"></i>
				<span>快捷操作</span>
			</div>
			<el-form :inline="true" class="nf-filter-form">
				<el-form-item class="nf-filter-actions">
					<el-button
						size="mini"
						type="primary"
						icon="el-icon-plus"
						:disabled="!isAuth('autonymType:add')"
						@click="addNotice">添加</el-button>
					<el-button
						size="mini"
						type="primary"
						plain
						icon="el-icon-refresh"
						@click="shauxin">刷新</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="payClassifyId" label="编号" width="50">
					<template slot-scope="scope">
						{{ scope.$index + 1 }}
					</template>
				</el-table-column>
				<el-table-column prop="id" label="ID">
				</el-table-column>
				<el-table-column prop="typeImg" label="图片">
					<template slot-scope="scope">
						<img :src="scope.row.typeImg" width="60" height="60" />
					</template>
				</el-table-column>
				<el-table-column prop="typeName" label="类型名称">
				</el-table-column>
				<el-table-column prop="remark" label="备注">
				</el-table-column>
				<!-- <el-table-column prop="sort" label="排序">
				</el-table-column> -->
				<el-table-column prop="createTime" label="创建时间">
				</el-table-column>
				<el-table-column label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('autonymType:update')"
							@click="amendBanner(scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('autonymType:delete')"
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
			<div style="margin-bottom: 10px;display: flex;">
				<span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
				<div style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
					<el-upload
						class="avatar-uploader"
						v-model="typeImg"
						:action="$http.adornUrlUp('alioss/upload')"
						:show-file-list="false"
						:on-success="handleAvatarSuccess"
						>
						<img v-if="typeImg" :src="typeImg" class="avatar" style="border-radius: 6px;width: 148px;height: 148px;"/>
						<i v-else class="el-icon-plus avatar-uploader-icon"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">类型名称：</span>
				<el-input style="width:50%;" v-model="typeName" placeholder="请输入类型名称"></el-input>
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
				typeName: '',
        remark:'',
				typeImg: '',
				id: '',
				sort: '',
				title: '添加'
			}
		},
		methods: {
      shauxin(){
        this.page = 1
        this.dataSelect()
      },
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('talentType/page'),
					method: 'post',
          data: this.$http.adornData({
					// params: this.$http.adornParams({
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
				this.typeImg = file.data
			},
			addNotice() {
        this.typeName = ''
        this.id = ''
        this.remark = ''
        this.sort = ''
        this.typeImg = ''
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
				if (this.typeName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入类型名称',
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
				if (this.typeImg == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					});
					return
				}
				if (this.title == '添加') {
					var url = 'talentType/save'
				} else {
					var url = 'talentType/edit'
				}
				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					data: this.$http.adornData({
						'id': this.id,
						'typeName': this.typeName,
						'remark': this.remark,
						// 'sort': this.sort,
						'typeImg': this.typeImg,
						// 'payClassifyId': this.payClassifyId,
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
        this.typeName =  rows.typeName
        this.id =  rows.id
        this.remark =  rows.remark
        this.typeImg = rows.typeImg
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

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}
</style>
