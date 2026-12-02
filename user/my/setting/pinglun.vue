<template>
	<view>
		<view class=" bg text-white radius u-skeleton-fillet">
			<!-- <view class="flex align-center justify-between">
				<view class="text-lg">用户评价</view>
				<view>
					<text class="text-sm margin-right-xs">查看更多</text>
					<image src="../../static/images/my/right_icon.png" style="width: 12upx;height: 20upx;"></image>
				</view>
			</view> -->
			<view class=" padding " v-for="(item,index) in commentList" :key="index">
				<view class="flex justify-between">
					<u-avatar :src="item.avatar" size="48"></u-avatar>
					<view class="flex-sub margin-left-sm" style="line-height: 46upx;">{{item.userName}}
					</view>
					<view class="flex">
						<u-icon v-for="ite in item.score" :key='ite' color="#2087fe" name="star-fill">
						</u-icon>
					</view>
				</view>
				<view class="margin-top-sm">{{item.content}}</view>
			</view>
		</view>
		<empty v-if="commentList.length == 0"></empty>
	</view>
</template>

<script>
	import empty from '../../components/empty.vue'
	export default {
		components: {
			empty
		},
		data() {
			return {
				commentList: [],
				page: 1,
				limit: 10,
				id: "",
				allType:'',
				shopUserId:''
			}
		},
		onLoad(option) {
			uni.showLoading({
				title:'加载中'
			})
			if(option.allType){
				this.allType = option.allType
				if(option.shopUserId){
					this.shopUserId = option.shopUserId
					this.getOrderComment()
				}
				if (option.id) {
					this.id = option.id
					this.getOrderComment()
				}
			}
			
			
		},
		onShow() {

		},
		methods: {
			// 评论
			getOrderComment() {
				if(this.allType==1){
					this.$Request.get("/app/takingComment/selectOrderTakingComment", {
						id: this.id,
						page: this.page,
						limit: this.limit
					}).then(res => {
						if (res.code == 0) {
							if (this.page == 1) {
								this.commentList =  res.data.list
							}else{
								this.commentList = [...this.commentList, ...res.data.list]
							}
							uni.hideLoading();
							uni.stopPullDownRefresh();
						}
					});
				}else if(this.allType==2){
					this.$Request.get("/app/takingComment/selectOrderTakingCommentByUserId", {
						userId: this.shopUserId,
						page: this.page,
						limit: this.limit
					}).then(res => {
						if (this.page == 1) {
							this.commentList =  res.data.list
						}else{
							this.commentList = [...this.commentList, ...res.data.list]
						}
						uni.hideLoading();
						uni.stopPullDownRefresh();
					});
				}
			
			},
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getOrderComment()
		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getOrderComment()
		},
	}
</script>

<style>
	page {
		background-color: #F7F7F7;
	}

	.bg {
		background: #ffffff;
	}
</style>
