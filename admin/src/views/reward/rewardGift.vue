<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">打赏管理</span>
			<h2 class="nf-page-hero__title">礼物管理</h2>
			<p class="nf-page-hero__desc">管理打赏礼物配置，支持按语言版本、状态与名称筛选，设置图片、金币、活力值与排序，以及新增、编辑与删除操作</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="phoneSelect">
				<el-form-item label="语言版本">
					<el-select v-model="languageTypeT" class="nf-filter-select" @change="animeDat1()">
						<el-option v-for="item in statesnum" :key="item.language" :label="item.remark"
							:value="item.language">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="状态">
					<el-select v-model="status1" class="nf-filter-select" @change="phoneSelect(status1)">
						<el-option v-for="item in statuss" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="名称">
					<el-input class="nf-filter-input" @keydown.enter.native="phoneSelect" placeholder="请输入名称"
						v-model="search" clearable>
					</el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="phoneSelect">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans2">重置</el-button>
					<el-button size="mini" type="primary" icon="el-icon-plus" :disabled="!isAuth('rewardGift:add')"
						@click="addNotice">添加礼物</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column fixed prop="giftId" label="编号" width="50">
				</el-table-column>
				<el-table-column prop="languageName" label="语言版本">
				</el-table-column>
				<el-table-column prop="giftImg" label="图片" width="100">
					<template slot-scope="scope">
						<img :src="scope.row.giftImg" alt="" class="nf-table-avatar" />
					</template>
				</el-table-column>
				<el-table-column prop="giftName" label="名称">
				</el-table-column>
				<el-table-column prop="giftMoney" label="金币">
				</el-table-column>
				<el-table-column prop="popularValue" label="活力值">
				</el-table-column>
				<el-table-column prop="sort" label="排序">
				</el-table-column>
				<el-table-column prop="status" label="状态">
					<template slot-scope="scope">
						<span class="nf-status-ok" v-if="scope.row.status==1">正常</span>
						<span v-if="scope.row.status==2">下架</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('rewardGift:update')"
							@click="amendBanner(scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('rewardGift:delete')"
							@click="deletes(scope.row)">删除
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

		<el-dialog :title="title" :visible.sync="dialogFormVisible" center width="80%">
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">语言版本：</span>
				<div style="display: inline-block;">
					<el-radio-group v-model="languageType">
						<el-radio v-for="(item,index) in statesnum" :key="item.language" :label="item.language"
							style="margin: 5px;">{{item.remark}}</el-radio>
					</el-radio-group>
				</div>
			</div>
			<div style="margin-bottom: 10px;display: flex;">
				<span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
				<div
					style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
					<el-upload class="avatar-uploader" v-model="giftImg" :action="$http.adornUrlUp('alioss/upload')"
						:show-file-list="false" :on-success="handleAvatarSuccess">
						<img v-if="giftImg" :src="giftImg" class="avatar"
							style="border-radius: 6px;width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">名称：</span>
				<el-input style="width:50%;" v-model="giftName" placeholder="请输入名称"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">价格：</span>
				<el-input style="width:50%;" v-model="giftMoney" placeholder="请输入名称"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">活力值：</span>
				<el-input style="width:50%;" v-model="popularValue" placeholder="请输入活力值"></el-input>
			</div>

			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">状态：</span>
				<el-radio-group v-model="status">
					<el-radio :label="1">正常</el-radio>
					<el-radio :label="2">下架</el-radio>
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
				giftName: '',
				giftMoney: '',
				popularValue: '',
				giftImg: '',
				giftId: '',
				sort: '',
				status: 1,
				status1: '',
				title: '添加',
				statuss: [{
						id: '',
						title: '全部'
					},
					{
						id: 1,
						title: '正常'
					},
					{
						id: 2,
						title: '下架'
					}
				],
				search: '',
				languageTypeT: '',
				statesnum: [{ //语言分类
					classificationName: '全部',
					classificationId: ''
				}],
				languageType: '',
			}
		},
		methods: {
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('gift/selectGiftPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'status': this.status1,
						'giftName': this.search,
						'languageType': this.languageTypeT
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
				this.giftImg = file.data
			},
			addNotice() {
				this.languageType = ''
				this.giftImg = ''
				this.giftId = ''
				this.giftName = ''
				this.status = 1
				this.giftMoney = ''
				this.sort = ''
				this.popularValue = 0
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
				if (this.languageType == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择语言版本',
						type: 'warning'
					})
					return
				}
				if (this.giftImg == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					});
					return
				}
				if (this.giftName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入名称',
						type: 'warning'
					});
					return
				}
				if (this.giftMoney === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入价格',
						type: 'warning'
					});
					return
				}
				if (this.popularValue === '' || this.popularValue == null) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入活力值',
						type: 'warning'
					});
					return
				}

				this.classify = 1
				if (this.title == '添加') {
					var url = 'gift/insertGift'
				} else {
					var url = 'gift/updateGift'
				}
				this.$http({
					url: this.$http.adornUrl(url),
					method: 'post',
					data: this.$http.adornData({
						'giftImg': this.giftImg,
						'giftId': this.giftId,
						'giftName': this.giftName,
						'giftMoney': this.giftMoney,
						'sort': this.sort,
						'status': this.status,
						'popularValue': this.popularValue,
						'languageType': this.languageType,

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
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}

				})
			},
			// 修改
			amendBanner(rows) {

				this.dialogFormVisible = true
				this.giftId = rows.giftId
				this.giftImg = rows.giftImg
				this.giftMoney = rows.giftMoney
				this.sort = rows.sort
				this.giftName = rows.giftName
				this.status - rows.status
				this.popularValue = rows.popularValue
				this.languageType = rows.languageType
				this.title = '修改'
			},
			//删除一级
			deletes(row) {
				let delid = row.giftId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('gift/deleteGift'),
						method: 'post',
						params: this.$http.adornParams({
							'giftId': delid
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
			// 查询
			phoneSelect() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans2() {
				this.status1 = ''
				this.search = ''
				this.page = 1
				this.dataSelect()
			},
			animeDat1() {
				this.page = 1
				this.dataSelect()
			},
			// 语言类型
			dataSelectYy() {
				this.$http({
					url: this.$http.adornUrl('admin/languageType/getLanguageTypeList'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						let returnData = data.data
						this.statesnum = returnData.records
						this.languageTypeT = this.statesnum[0].language
						this.dataSelect()
					}
				})
			}
		},
		mounted() {
			this.dataSelectYy()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input,
	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-actions .el-button + .el-button {
		margin-left: 8px !important;
		margin-top: 0 !important;
	}

	.nf-table-avatar {
		width: 60px;
		height: 60px;
		object-fit: cover;
		border-radius: 6px;
		vertical-align: middle;
	}

	.nf-status-ok {
		color: #008200;
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}
</style>
