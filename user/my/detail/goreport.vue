<template>
	<view class="bonus-main">
		<view class="list-item" v-if="matchdata.length>0" :show-arrow="false" v-for="(item, index) in matchdata"
			:key="index">
			<view class="list-item-wrap">
				<view v-if="item.image">
					<image v-for="(imgs,ind) in item.image" :key="ind" :src="imgs"
						:class="item.image.length>1?'img2':'img1'" @click="selectImage(item.image,ind)"
						mode="aspectFill">
					</image>
				</view>
				<view style="padding: 20rpx 30rpx;">
					<view class="list-title">{{$t('tousu.content')}}：{{ item.content }}</view>
					<view class="list-title" style="margin-top: 10upx;">{{$t('tousu.tsr')}}：{{ item.byUserName }}</view>
					<view style="display: flex;justify-content: space-between;margin-top: 10rpx;">
						<view>
							<text>{{$t('tousu.data')}}：{{ item.createAt }}</text>
						</view>
					</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==0">{{$t('tousu.status')}}：{{$t('tousu.dcl')}}
					</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==1">{{$t('tousu.status')}}：{{$t('tousu.ybh')}}
					</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==2">{{$t('tousu.status')}}：{{$t('tousu.yfh')}}
					</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==3">{{$t('tousu.status')}}：{{$t('tousu.ysc')}}
					</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==4">{{$t('tousu.status')}}：{{$t('tousu.ycl')}}</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==1">
						{{$t('tousu.bhnr')}}：{{ item.auditContent }}</view>
					<view class="list-title" style="margin-top: 10upx;" v-if="item.status==4">
						{{$t('tousu.clnr')}}：{{ item.auditContent }}</view>
				</view>
			</view>
		</view>
		<!-- 加载更多提示 -->
		<empty v-if="matchdata.length === 0" :des="$t('empty.zwsj')" show="false"></empty>
	</view>
</template>

<script>
	import empty from '@/components/empty.vue'
	export default {
		components: {
			empty
		},
		data() {

			return {
				page: 1,
				size: 5,
				userId: '',
				type: 3,
				loadingType: 0,
				scrollTop: false,
				matchdata: [],

			};
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('setting.tousu')
			})
			this.mymatch()
		},
		methods: {
			selectImage(image, index) {
				let _this = this;
				let imgsArray = image;
				uni.previewImage({
					current: index,
					urls: imgsArray
				});
			},
			mymatch() {
				this.loadingType = 1;
				uni.showLoading({
					title: this.$t('loadingText.jzz')+'...'//加载中
				});
				let userId = this.$queue.getData("userId");
				this.$Request.getT(`/app/message/selectMessageByUserId?page=${this.page}&limit=${this.size}&state=3`).then(
					res => {
						if (res.code === 0) {
							if (this.page === 0) {
								this.matchdata = [];
							}
							res.data.list.forEach(d => {
								d.image = d.image.split(',');
								this.matchdata.push(d);
							});
							if (res.data.list.length === this.size) {
								this.loadingType = 0
							} else {
								this.loadingType = 3
							}
							uni.hideLoading()
						} else {
							this.loadingType = 2;
							uni.hideLoading();
						}
					});
			},
			// 删除
			disposeDelete(item) {
				uni.showModal({
					title: this.$t('tip.detetit'),//删除提醒
					content: this.$t('tip.pladetetit'),//确定要删除此条信息？
					cancelText: this.$t('index.qx'),
					confirmText: this.$t('index.sure'),
					success: e => {
						if (e.confirm) {
							this.$Request.getT(`/userReport/delete?id=${item.id}`).then(res => {
								if (res.status === 0) {
									// this.$queue.showToast('删除成功');
									uni.showToast({
										title:this.$t('toastText.sccg')
									})
									this.page = 1
									this.matchdata = [];
									this.mymatch()
								}
							});
						}
					}
				});
			},

		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.mymatch(this.tabIndex);
		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.mymatch(this.tabIndex);
		}
	};
</script>

<style>
	page {
		background-color: #F5F5F5;
	}

	.list-item {
		background-color: #FFFFFF;
		border-radius: 16rpx;
		margin: 0 20rpx 20rpx 20rpx;
	}

	.img1 {
		width: 100%;
		height: 400rpx;
		border-radius: 12rpx;
	}

	.img2 {
		width: 210rpx;
		height: 210rpx;
		margin-top: 15rpx;
		margin-right: 10rpx;
		margin-left: 16rpx;
		border-radius: 12rpx;
	}
</style>