<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">排行榜</span>
			<h2 class="nf-page-hero__title">排行榜管理</h2>
			<p class="nf-page-hero__desc">查看礼物与老板排行榜数据，支持按用户昵称、联系电话筛选查询</p>
		</div>

		<div class="nf-filter-card" v-if="activeName === 'liwu' || activeName === 'laoban'">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入用户昵称"
						v-model="userName"></el-input>
				</el-form-item>
				<el-form-item label="联系电话">
					<el-input class="nf-filter-input" @keydown.enter.native="select" placeholder="请输入联系电话"
						v-model="phone"></el-input>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
				</el-form-item>
			</el-form>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">

			<!-- <el-tab-pane label="报名排行榜" name="first">
				<div style="display: inline-block;">
					<div style="position: relative;display: inline-block;">
						<span>用户昵称:</span>
						<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入用户昵称"
							v-model="userName">
						</el-input>&nbsp;&nbsp;
					</div>
					<div style="position: relative;display: inline-block;">
						<span>电话:</span>
						<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入电话"
							v-model="phone">
						</el-input>&nbsp;&nbsp;
					</div>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
					</el-button>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
					</el-button>
				</div>
				<el-table v-loading="tableDataLoading" :data="homeData.list">
					<el-table-column prop="userId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户昵称">
						<template slot-scope="scope">
							<div style="color: #4f9dec;cursor: pointer;" @click="updatesvideo(scope.row)">
								{{scope.row.userName?scope.row.userName:'未绑定'}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="phone" label="电话">
					</el-table-column>
					<el-table-column prop="counts" label="报名次数">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane>
			<el-tab-pane label="活动排行榜" name="second">
				<div style="display: inline-block;">
					<div style="position: relative;display: inline-block;">
						<span>发布人昵称:</span>
						<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入发布人昵称"
							v-model="userName">
						</el-input>&nbsp;&nbsp;
					</div>
					<div style="position: relative;display: inline-block;">
						<span>联系电话:</span>
						<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入联系电话"
							v-model="phone">
						</el-input>&nbsp;&nbsp;
					</div>
					<div style="position: relative;display: inline-block;">
						<span>活动名称:</span>
						<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入活动名称"
							v-model="activityName">
						</el-input>&nbsp;&nbsp;
					</div>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
					</el-button>
					<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
					</el-button>
				</div>
				<el-table v-loading="tableDataLoading" :data="homeData.list">
					<el-table-column prop="activityId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="nickName" label="发布人昵称">
						<template slot-scope="scope">
							　<span style="color: #4f9dec;cursor: pointer;"
								@click="updatesvideo(scope.row)">{{scope.row.userName?scope.row.userName:'未绑定'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="activityPhone" label="联系电话">
					</el-table-column>
					<el-table-column prop="activityName" label="活动名称">
					</el-table-column>
					<el-table-column prop="counts" label="报名次数">
					</el-table-column>
				</el-table>
				<div style="text-align: center;margin-top: 10px;">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
						layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
					</el-pagination>
				</div>
			</el-tab-pane> -->
			<el-tab-pane label="礼物排行榜" name="liwu">
				<div class="nf-table-card">
					<el-table v-loading="tableDataLoading" :data="homeData.list">
						<el-table-column prop="userId" label="编号" width="80">
							<template slot-scope="scope">
								<span>{{scope.$index+1}}</span>
							</template>
						</el-table-column>
						<el-table-column prop="userId" label="用户编号" width="80">
						</el-table-column>
						<el-table-column prop="userName" label="用户昵称">
							<template slot-scope="scope">
								<span class="nf-text-accent nf-link" @click="updatesvideo(scope.row)">
									{{scope.row.userName?scope.row.userName:'未绑定'}}
								</span>
							</template>
						</el-table-column>
						<el-table-column prop="phone" label="联系电话">
						</el-table-column>
						<el-table-column prop="totalMoney" label="收到礼物金额">
						</el-table-column>
					</el-table>
					<div class="nf-pagination-wrap">
						<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
							:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
							layout="total,sizes, prev, pager, next,jumper" :total="homeData.total">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="老板排行榜" name="laoban">
				<div class="nf-table-card">
					<el-table v-loading="tableDataLoading" :data="homeData.list">
						<el-table-column prop="userId" label="编号" width="80">
							<template slot-scope="scope">
								<span>{{scope.$index+1}}</span>
							</template>
						</el-table-column>
						<el-table-column prop="userId" label="用户编号" width="80">
						</el-table-column>
						<el-table-column prop="userName" label="用户昵称">
							<template slot-scope="scope">
								<span class="nf-text-accent nf-link" @click="updatesvideo(scope.row)">
									{{scope.row.userName?scope.row.userName:'未绑定'}}
								</span>
							</template>
						</el-table-column>
						<el-table-column prop="phone" label="联系电话">
						</el-table-column>
						<el-table-column prop="totalMoney" label="赠送礼物金额">
						</el-table-column>
					</el-table>
					<div class="nf-pagination-wrap">
						<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
							:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
							layout="total,sizes, prev, pager, next,jumper" :total="homeData.total">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
			<!-- <el-tab-pane label="群组排行榜" name="qunzu">
      	<div style="display: inline-block;">
          <div style="position: relative;display: inline-block;">
          	<span>群组名称:</span>
          	<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入群组名称"
          		v-model="qunTitle">
          	</el-input>&nbsp;&nbsp;
          </div>
      		<div style="position: relative;display: inline-block;">
      			<span>用户昵称:</span>
      			<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入用户昵称"
      				v-model="userName">
      			</el-input>&nbsp;&nbsp;
      		</div>
      		<div style="position: relative;display: inline-block;">
      			<span>联系电话:</span>
      			<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入联系电话"
      				v-model="phone">
      			</el-input>&nbsp;&nbsp;
      		</div>
      		<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
      		</el-button>
      		<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
      		</el-button>
      	</div>
      	<el-table v-loading="tableDataLoading" :data="homeData.list">
      		<el-table-column prop="userId" label="编号" width="80">
      		  <template slot-scope="scope">
      		  	　<span>{{scope.$index+1}}</span>
      		  </template>
      		</el-table-column>
      		<el-table-column prop="username" label="用户昵称">
      			<template slot-scope="scope">
      				　<span style="color: #4f9dec;cursor: pointer;"
      					@click="updatesvideo(scope.row)">{{scope.row.username?scope.row.username:'未绑定'}}</span>
      			</template>
      		</el-table-column>
      		<el-table-column prop="phone" label="联系电话" width="160">
      		</el-table-column>
          <el-table-column prop="groupName" label="群组名称">
          </el-table-column>
      		<el-table-column prop="realPeopleJoinCount" label="实际加入人数">
      		</el-table-column>
      	</el-table>
      	<div style="text-align: center;margin-top: 10px;">
      		<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
      			:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
      			layout="total,sizes, prev, pager, next,jumper" :total="homeData.total">
      		</el-pagination>
      	</div>
      </el-tab-pane>
      <el-tab-pane label="群支付排行榜" name="qunzhifu">
      	<div style="display: inline-block;">
          <div style="position: relative;display: inline-block;">
          	<span>群组名称:</span>
          	<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入群组名称"
          		v-model="qunTitle">
          	</el-input>&nbsp;&nbsp;
          </div>
      		<div style="position: relative;display: inline-block;">
      			<span>用户昵称:</span>
      			<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入用户昵称"
      				v-model="userName">
      			</el-input>&nbsp;&nbsp;
      		</div>
      		<div style="position: relative;display: inline-block;">
      			<span>联系电话:</span>
      			<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入联系电话"
      				v-model="phone">
      			</el-input>&nbsp;&nbsp;
      		</div>
      		<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
      		</el-button>
      		<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
      		</el-button>
      	</div>
      	<el-table v-loading="tableDataLoading" :data="homeData.list">
      		<el-table-column prop="userId" label="编号" width="80">
      		  <template slot-scope="scope">
      		  	　<span>{{scope.$index+1}}</span>
      		  </template>
      		</el-table-column>
      		<el-table-column prop="userName" label="用户昵称">
      			<template slot-scope="scope">
      				　<span style="color: #4f9dec;cursor: pointer;"
      					@click="updatesvideo(scope.row)">{{scope.row.userName?scope.row.userName:'未绑定'}}</span>
      			</template>
      		</el-table-column>
      		<el-table-column prop="phone" label="联系电话">
      		</el-table-column>
          <el-table-column prop="groupName" label="群组名称">
          </el-table-column>
      		<el-table-column prop="groupMoney" label="群费用总金额">
      		</el-table-column>
      	</el-table>
      	<div style="text-align: center;margin-top: 10px;">
      		<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
      			:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
      			layout="total,sizes, prev, pager, next,jumper" :total="homeData.total">
      		</el-pagination>
      	</div>
      </el-tab-pane>
      <el-tab-pane label="词汇搜索排行榜" name="cihuisousuo">
      	<div style="display: inline-block;">
          <div style="position: relative;display: inline-block;">
          	<span>词汇名称:</span>
          	<el-input style="width: 200px;" @keydown.enter.native="select" placeholder="请输入词汇名称"
          		v-model="qunTitle">
          	</el-input>&nbsp;&nbsp;
          </div>
      		<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
      		</el-button>
      		<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
      		</el-button>
      	</div>
      	<el-table v-loading="tableDataLoading" :data="homeData.list">
      		<el-table-column prop="userId" label="编号" width="80">
      		  <template slot-scope="scope">
      		  	　<span>{{scope.$index+1}}</span>
      		  </template>
      		</el-table-column>
          <el-table-column prop="searchContent" label="搜索内容">
          </el-table-column>
          <el-table-column prop="searchCount" label="搜索次数">
          </el-table-column>
      	</el-table>
      	<div style="text-align: center;margin-top: 10px;">
      		<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
      			:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
      			layout="total,sizes, prev, pager, next,jumper" :total="homeData.total">
      		</el-pagination>
      	</div>
      </el-tab-pane> -->
		</el-tabs>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				size: 10,
				page: 1,
				state: '',
				limit: 10,
				userName: '',
				phone:'',
        qunTitle:'',
				activityName:'',
				type: 3,
				activeName: 'liwu',
				tableDataLoading: true,
				homeData: {},
				role:1,
				cityList:[],
				cityName:'',

			}
		},
		methods: {

			handleSizeChange1(val) {
				this.limit = val
				this.homeSelect()
			},
			handleCurrentChange1(val) {
				this.page = val
				this.homeSelect()
			},
			handleClick(tab, event) {
				this.page = 1
				if (tab._props.label == '报名排行榜') {
					this.type = 1
					this.homeSelect()
				}
				if (tab._props.label == '活动排行榜') {
					this.type = 2
					this.homeSelect()
				}
				if (tab._props.label == '礼物排行榜') {
					this.type = 3
					this.homeSelect()
				}
				if (tab._props.label == '老板排行榜') {
					this.type = 4
					this.homeSelect()
				}
        if (tab._props.label == '群组排行榜') {
        	this.type = 5
        	this.homeSelect()
        }
        if (tab._props.label == '群支付排行榜') {
        	this.type = 6
        	this.homeSelect()
        }
        if (tab._props.label == '词汇搜索排行榜') {
        	this.type = 7
        	this.homeSelect()
        }


			},
			// 信息数据
			homeSelect() {
				this.tableDataLoading = true
					if(this.type == 1){
						this.$http({
							url: this.$http.adornUrl('activityApply/selectActivityApplyRankingList'),
							method: 'get',
							params: this.$http.adornParams({
								'page': this.page,
								'limit': this.limit,
								'userName': this.userName,
								'phone': this.phone,
							})
						}).then(({
							data
						}) => {
							this.tableDataLoading = false
							let returnData = data.data

							console.log(data.data.state)
							this.homeData = data.data
						})
					}else if(this.type == 2){
						this.$http({
							url: this.$http.adornUrl('activity/selectActivityRankingList'),
							method: 'get',
							params: this.$http.adornParams({
								'page': this.page,
								'limit': this.limit,
								'userName': this.userName,
								'phone': this.phone,
								'activityName':this.activityName
							})
						}).then(({
							data
						}) => {
							this.tableDataLoading = false
							let returnData = data.data

							console.log(data.data.state)
							this.homeData = data.data
						})
					}else if(this.type == 3||this.type == 4){
						this.$http({
							url: this.$http.adornUrl('gift/giftRankingList'),
							method: 'post',
							data: this.$http.adornData({
								'pageNum': this.page,
								'pageSize': this.limit,
								'userName': this.userName,
								'type': this.type,
								'userId':'',
								'phone':this.phone,
                // 'qunTitle':this.qunTitle
							})
						}).then(({
							data
						}) => {
							this.tableDataLoading = false
							let returnData = data.data

							console.log(data.data.state)
							this.homeData = data.data
						})
					}else if(this.type == 5){

            this.$http({
            	url: this.$http.adornUrl('groupInfo/groupJoinRank'),
            	method: 'post',
            	data: this.$http.adornData({
            		'pageNum': this.page,
            		'pageSize': this.limit,
                'userName': this.userName,
                'phone':this.phone,
                'groupName':this.qunTitle,
                'typeId':'',
            	})
            }).then(({
            	data
            }) => {
            	this.tableDataLoading = false
            	let returnData = data.data

            	console.log(data.data.state)
            	this.homeData = data.data
            })
          }else if(this.type == 6){

            this.$http({
            	url: this.$http.adornUrl('groupInfo/groupMoneyRank'),
            	method: 'post',
            	data: this.$http.adornData({
            		'pageNum': this.page,
            		'pageSize': this.limit,
                'userName': this.userName,
                'phone':this.phone,
                'groupName':this.qunTitle,
                'typeId':'',
                'payStatus':1,
            	})
            }).then(({
            	data
            }) => {
            	this.tableDataLoading = false
            	let returnData = data.data

            	console.log(data.data.state)
            	this.homeData = data.data
            })
          }else if(this.type == 7){

            this.$http({
            	url: this.$http.adornUrl('searchRecord/groupByKeys'),
            	method: 'post',
            	data: this.$http.adornData({
            		'pageNum': this.page,
            		'pageSize': this.limit,
                'keys':this.qunTitle
            	})
            }).then(({
            	data
            }) => {
            	this.tableDataLoading = false
            	let returnData = data.data

            	console.log(data.data.state)
            	this.homeData = data.data
            })
          }


			},

			// 详情跳转
			updatesvideo(row) {
				if (row.userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: row.userId
						}
					})
				} else {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '未绑定用户',
						type: 'warning'
					})
					return
				}

			},
			// 查询
			select() {
				this.page = 1
				this.homeSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.userName = ''
				this.phone = ''
				this.activityName = ''
        this.qunTitle = ''
				this.homeSelect()
			},
			// 获取城市
			classSelect() {
				this.$http({
					url: this.$http.adornUrl('city/selectCityList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': 1,
						'limit': '',
						'city':'',
						'status':'',

					})
				}).then(({
					data
				}) => {
					console.log('', data)
					if (data.code == 0) {
						let returnData = data.data
						this.cityList = returnData
						this.cityName = this.cityList[0].city
					} else {

					}


				})
			},

		},
		mounted() {
			this.homeSelect()
			this.classSelect()
		}
	}
</script>

<style scoped>
	.nf-filter-input {
		width: 200px;
	}

	.nf-text-accent {
		color: var(--nf-brand, #ff56b6);
	}

	.nf-link {
		cursor: pointer;
	}

	.nf-tabs-bar {
		margin-bottom: 0;
	}

	.nf-tabs-bar >>> .el-tabs__header {
		margin-bottom: 0;
		background: var(--nf-card-bg, #fff);
		border: 1px solid var(--nf-border, #E8EAED);
		border-bottom: none;
		border-radius: 8px 8px 0 0;
		padding: 0 16px;
		box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, 0.06));
	}

	.nf-tabs-bar >>> .el-tabs__content {
		overflow: visible;
	}

	.nf-tabs-bar .nf-table-card {
		margin-bottom: 0;
		border-radius: 0 0 8px 8px;
		margin-top: 0;
	}

	.nf-pagination-wrap {
		text-align: center;
		margin-top: 12px;
		padding-top: 12px;
		border-top: 1px solid var(--nf-border, #E8EAED);
	}
</style>
