<template>
	<view>
		<view>
			<view class="itembox" v-for="(item,index) in list" :key="index" v-if="item.user">
				<view class="flex align-center ">
					<image class="aratr" :src="item.user.avatar?item.user.avatar:'../../static/logo.png'"
						@click="gozhuye(item)"></image>
					<view class="margin-left-sm flex-sub">
						<view class="tile">{{item.user.userName}}</view>
						<view class="flex aligin-center margin-tb-xs">
							<view class="womansex" v-if="item.user.sex ==2">
								<image src="../../static/images/jiaoyou/woman.png"></image>
								{{item.user.age}}
							</view>
							<view class="mansex" v-if="item.user.sex ==1">
								<image src="../../static/images/jiaoyou/man.png"></image>
								{{item.user.age}}
							</view>
							<view class="leble" v-if="item.user.label">{{item.user.label}}</view>
						</view>
						<view class="tit">
							<text v-if="item.user.address">IP:{{item.user.address}} / </text>
							<text v-if="item.user.height">{{item.user.height}} cm / </text>
							<text v-if="item.user.weight"> {{item.user.weight}} kg</text>
						</view>
					</view>
				</view>
				<view class="flex aligin-center justify-end" v-if="item.status==1">
					<view class="sure" @click="submitSure(item)">同意</view>
					<view class="jujbtn" @click="submitJj(item)">拒绝</view>
					
				</view>
				<view class="flex aligin-center justify-end" style="color: #9176FF;" v-if="item.status==3">
					已拒绝
				</view>
				<view class="flex aligin-center justify-end" style="color: #9176FF;" v-if="item.status==2">
					已同意
				</view>
			</view>
		</view>
		<empty v-if="list.length==0" content="暂无好友申请"></empty>
	</view>
</template>

<script>
	import empty from '@/components/empty.vue'
	export default {
		components:{
			empty
		},
		data() {
			return {
				page: 1,
				limit: 10,
				list: [],
				pages: 1
			}
		},
		onLoad() {
			uni.showLoading({
				title: '加载中...',
			})
			this.getlist()
		},
		onShow() {

		},
		methods: {
			// 跳转主页
			gozhuye(e) {
				uni.navigateTo({
					url: '/my/gird/zhuye?userId=' + e.userId
				})
			},
			// 拒绝
			submitJj(e) {
				this.$Request.postT("/app/userApply/auditUserApply", { //2已通过 3已拒绝
					id: e.userApplyId,
					status: 3
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title:'已拒绝',
							icon:'none'
						})
						this.page = 1
						this.getlist()
					}
				});
			},
			// 同意
			submitSure(e) {
				this.$Request.postT("/app/userApply/auditUserApply", { //2已通过 3已拒绝
					id: e.userApplyId,
					status: 2
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title:'已同意',
							icon:'none'
						})
						this.page = 1
						this.getlist()
					}
				});
			},
			// 好友申请列表
			getlist() {
				let data = {
					page: this.page,
					limit: this.limit,
					userId: uni.getStorageSync('userId')
				}
				this.$Request.getT("/app/userApply/selectUserApplyByUserIssueId", data).then(res => {
					if (res.code == 0) {
						this.pages = res.data.totalPage
						if (this.page == 1) {
							this.list = res.data.list
						} else {
							this.list = [...this.list, ...res.data.list]
						}
						uni.stopPullDownRefresh();
						uni.hideLoading()
					}
				});
			}
		},
		onReachBottom: function() {
			if (this.pages > this.page) {
				this.page = this.page + 1;
				this.getlist()
			}

		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getlist()
		}
	}
</script>

<style lang="scss">
	page {
		background: #F2F2F2;
	}

	.itembox {
		background: #FFFFFF;
		border-radius: 24rpx;
		padding: 20rpx 30rpx;
		margin: 20rpx 30rpx;

		.aratr {
			width: 100rpx;
			height: 100rpx;
			border-radius: 55rpx;
		}

		.tile {
			font-family: Source Han Sans CN;
			font-weight: bold;
			font-size: 32rpx;
			color: #191919;
		}

		.womansex {
			background: #FFEBF3;
			border-radius: 35rpx;
			padding: 4rpx 15rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 20rpx;
			color: #FA6D8C;
			margin-right: 20rpx;

			image {
				width: 18rpx;
				height: 18rpx;
				margin-right: 5rpx;
			}
		}

		.mansex {
			background: #E0EDFD;
			border-radius: 35rpx;
			padding: 4rpx 15rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 20rpx;
			color: #518DF7;
			margin-right: 20rpx;

			image {
				width: 18rpx;
				height: 18rpx;
				margin-right: 5rpx;
			}
		}

		.leble {
			background: linear-gradient(90deg, #CCE6FF 0%, #7EBEFC 100%);
			border-radius: 35rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 20rpx;
			color: #FFFFFF;
			padding: 4rpx 15rpx;
		}

		.tit {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 22rpx;
			color: #999999;
		}

		.sure {
			background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
			border-radius: 12rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 26rpx;
			color: #FFFFFF;
			padding: 15rpx 30rpx;
		}

		.jujbtn {
			border: 1px solid #9176FF;
			border-radius: 12rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 26rpx;
			color: #9176FF;
			padding: 15rpx 30rpx;
			margin-left: 25rpx;
		}
	}
</style>