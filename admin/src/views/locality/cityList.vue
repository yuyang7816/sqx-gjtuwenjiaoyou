x<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">城市管理</span>
			<h2 class="nf-page-hero__title">城市列表</h2>
			<p class="nf-page-hero__desc">管理业务城市配置，支持按状态与城市名称筛选，可添加、修改、删除与启用切换</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="handleClick">
				<el-form-item label="状态">
					<el-select v-model="statusT" class="nf-filter-select" @change="handleClick()">
						<el-option v-for="item in statuss" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="城市名称">
					<el-input class="nf-filter-input" @keydown.enter.native="handleClick" clearable placeholder="请输入城市名称"
						v-model="cityT">
					</el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="handleClick()">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="clesrClick()">重置</el-button>
					<el-button size="mini" type="primary" icon="el-icon-plus"
						:disabled="!isAuth('cityList:add')" @click="classAdd(0)">添加</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.list">
				<el-table-column prop="cityId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="city" label="城市名称">
				</el-table-column>
				<el-table-column prop="status" label="状态" width="100">
					<template slot-scope="scope">
						<el-switch v-model="scope.row.status" @change="change(scope.row)"
							:disabled="!isAuth('cityList:update')" :active-value="openValue2" :inactive-value="closeValue2"
							active-color="#13ce66" inactive-color="#ff4949">
						</el-switch>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="160">
				</el-table-column>
				<el-table-column label="操作" prop="id" width="170" align="center">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('cityList:update')"
							@click="classAdd(scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('cityList:delete')"
							@click="classdelete(scope.row)">删除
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
		<!-- 添加、修改 -->
		<el-dialog :title="titles" :visible.sync="dialogFormVisible9" center width="80%">
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">类型名称：</span>
				<el-input style="width:50%;" v-model="gameName" type="text" placeholder="请输入类型名称"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">活动规则：</span>
				<el-radio-group v-model="gameStatus">
					<el-radio :label="1">开启</el-radio>
					<el-radio :label="2">关闭</el-radio>
				</el-radio-group>
			</div>

			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible9 = false">取 消</el-button>
				<el-button type="primary" @click="refuseto1()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	import {
		quillEditor
	} from 'vue-quill-editor'
	import 'quill/dist/quill.core.css'
	import 'quill/dist/quill.snow.css'
	import 'quill/dist/quill.bubble.css'
	import quillConfig from './quill-config.js'
	import axios from 'axios';
	import {
		jsonp
	} from 'vue-jsonp'
	import {
		provinceAndCityData,
		regionData,
		provinceAndCityDataPlus,
		regionDataPlus,
		CodeToText,
		TextToCode
	} from 'element-china-area-data'
	var cityOptions = []
	var geocoder, map, markersArray = [];
	export default {
		components: {
			quillEditor
		},
		data() {
			return {
				size: 5,
				page: 1,
				limit: 10,
				openValue2: 1,
				closeValue2: 2,
				activeName: 'first',
				tableDataLoading: true,
				dialogFormVisible9: false,
				id: '',
				percentage2: 0, //进度条
				gameId: '', //游戏id
				tableData: {},
				titles: '添加',
				gameName: '',
				gameIds: '',
				gameImg: '',
				gameDetails: '',
				gameStatus: '',
				gameType: 1,
				cityT:'',
				statusT: '',
				statuss: [{
						id: '',
						title: '全部'
					},
					{
						id: 1,
						title: '开启'
					},
					{
						id: 2,
						title: '关闭'
					},
				],

			}
		},
		methods: {

			handleSizeChange(val) {
				this.limit = val
				this.classSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.classSelect()
			},
			handleClick() {
				this.page = 1
				this.classSelect()
			},
			// 重置
			clesrClick(){
				this.page = 1
				this.cityT = '' 
				this.statusT = ''
				this.classSelect()
			},
			// 封面图片上传
			handleAvatarSuccess1(file) {
				this.gameImg = file.data;
			},
			onprogress2(event, file, fileList) {
				console.log('event, file, fileList', parseInt(event.percent))
				this.percentage2 = parseInt(event.percent)
			},
			// 获取活动类型数据
			classSelect() {
				this.$http({
					url: this.$http.adornUrl('city/selectCityList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'city':this.cityT,
						'status':this.statusT,
						
					})
				}).then(({
					data
				}) => {
					console.log('', data)
					if (data.code == 0) {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableData = returnData
					} else {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: data.msg,
							type: 'warning'
						});
					}


				})
			},
			// 添加活动类型
			classAdd(row) {
				console.log('row', row)
				if (row != 0) {
					this.titles = '修改'
					this.gameName = row.city
					this.gameIds = row.cityId
					this.gameStatus = row.status
				} else {
					this.titles = '添加'
					this.gameName = ''
					this.gameIds = ''
					this.gameStatus = ''
				}
				this.dialogFormVisible9 = true

			},
			// 启用与否
			change(row) {
				this.$http({
					url: this.$http.adornUrl('city/updateCity'),
					method: 'post',
					data: this.$http.adornData({
						'cityId': row.cityId,
						'status': row.status,
						'city':row.city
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
								this.classSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {
								this.classSelect()
							}
						})
					}

				})
			},
			// 提交修改、添加活动类型
			refuseto1() {
				
				if (this.gameName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入类型名称',
						type: 'warning'
					})
					return
				}
					if (this.titles == '添加') {
						var urls = 'city/insertCity'
					} else {
						var urls = 'city/updateCity'
					}
					this.$http({
						url: this.$http.adornUrl(urls),
						method: 'post',
						// params: this.$http.adornParams({
						data: this.$http.adornData({
							'city': this.gameName,
							'status': this.gameStatus,
							'cityId': this.gameIds,
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.dialogFormVisible9 = false
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.gameName = ''
									this.classSelect()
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
			// 删除活动类型
			classdelete(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('city/deleteCity'),
						method: 'post',
						params: this.$http.adornParams({
							'cityId':row.cityId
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
									this.classSelect()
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
		},
		mounted() {
			this.classSelect()
		}
	}
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-select {
		width: 150px;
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
</style>