<template>
	<view>
		<textarea v-model="content" class="text-white text-df flex-sub" placeholder="请输入信息内容" maxlength="100"
			placeholder-style="text-align: left;"
			style="height: 300upx;width: 95%;margin: 20rpx;text-align: left;background: #FFFFFF;padding: 20rpx;border-radius: 15rpx;"></textarea>

		<view class="padding-lr-sm" v-if="type == 0">
			<u-button :custom-style="customStyle1" :hair-line="false" @click="save()">
				添加
			</u-button>
		</view>
		<view class="padding-lr-sm" style="margin-top: 100rpx;display: flex;" v-if="type == 1">
			<u-button style="width: 48%;margin-right: 20rpx;" :custom-style="customStyle2" :hair-line="false"
				@click="deleteMsg()">
				删除
			</u-button>
			<u-button style="width: 48%;" :custom-style="customStyle1" :hair-line="false" @click="updateMsg()">
				保存
			</u-button>
		</view>
		<!-- modal弹窗 -->
		<u-modal :show="meShowModel" :content="meContent" :title="meTitle" :show-cancel-button='meShowCancel'
			@cancel="meHandleClose" @confirm="meHandleBtn" :confirmText='meConfirmText'
			:cancelText='meCancelText'></u-modal>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				//弹窗
				meShowModel: false, //是否显示弹框
				meShowCancel: true, //是否显示取消按钮
				meTitle: '提示', //弹框标题
				meContent: '', //弹框内容
				meConfirmText: '确认', //确认按钮的文字
				meCancelText: '取消', //关闭按钮的文字
				meIndex: '', //弹窗的key
				customStyle1: {
					backgroundColor: "#9176FF",
					border: 0,
					color: "#FFF",
					height: '98rpx'
				},
				customStyle2: {
					backgroundColor: "#ffffff",
					border: 0,
					color: "#000",
					height: '98rpx'
				},
				id: '',
				type1: 0, //0,常用语，1，自动回复
				type: 0, //0，添加  1，编辑
				content: ''
			}
		},
		onLoad(d) {
			this.type = d.type;
			if (d.type == 1) {
				uni.setNavigationBarTitle({
					title: '编辑信息'
				})
			}
			this.type1 = d.type1;
			if (this.type1 == 1) {
				this.getDetailMsg();
			}
			if (d.id) {
				this.id = d.id;
				this.getDetailMsg();
			}
		},
		methods: {
			//确认
			meHandleBtn() {
				let that = this
				if (this.meIndex == 'm1') {
					if (that.type1 == 0) {
						that.$Request.postT('/app/message/deleteMessage?id=' + that.id).then(res => {
							if (res.code == 0) {
								uni.hideLoading();
								that.$queue.showToast('删除成功！')
								that.content = '';
								setTimeout(d => {
									uni.navigateBack();
								}, 1000);
							} else {
								uni.hideLoading();
								that.$queue.showToast(res.msg)
							}
						});
					} else {
						let data = {
							msg: ''
						}
						that.$Request.postJson('/app/user/updateUser', data).then(res => {
							if (res.code == 0) {
								uni.hideLoading();
								that.$queue.showToast('删除成功！')
								that.content = '';
								setTimeout(d => {
									uni.navigateBack();
								}, 1000);
							} else {
								uni.hideLoading();
								that.$queue.showToast(res.msg)
							}
						});
					}
				}
				if (this.meIndex == 'm2') {
					let userId = this.$queue.getData('userId');
					let data = {
						state: 20,
						userId: userId,
						content: this.content,
						id: this.id
					}
					if (that.type1 == 0) {
						that.$Request.postJson('/app/message/updateMessage', data).then(res => {
							if (res.code == 0) {
								uni.hideLoading();
								that.$queue.showToast('修改成功！')
								that.content = '';
								setTimeout(d => {
									uni.navigateBack();
								}, 1000);
							} else {
								uni.hideLoading();
								that.$queue.showToast(res.msg)
							}
						});
					} else {
						let data = {
							msg: that.content
						}
						that.$Request.postJson('/app/user/updateUser', data).then(res => {
							if (res.code == 0) {
								uni.hideLoading();
								that.$queue.showToast('修改成功！')
								that.content = '';
								setTimeout(d => {
									uni.navigateBack();
								}, 1000);
							} else {
								uni.hideLoading();
								that.$queue.showToast(res.msg)
							}
						});
					}

				}
			},
			//取消
			meHandleClose() {
				let that = this
				that.meShowModel = false
				if (that.meIndex == 'm1') {

				}
			},
			deleteMsg() {
				let that = this
				let userId = this.$queue.getData('userId');
				that.meShowModel = true
				that.meTitle = '温馨提示'
				that.meContent = '您确认要删除当前信息吗？'
				that.meIndex = 'm1'
			},
			updateMsg() {
				let that = this
				that.meShowModel = true
				that.meTitle = '温馨提示'
				that.meContent = '您确认要修改当前信息吗？'
				that.meIndex = 'm2'
			},
			getDetailMsg() {
				if (this.type1 == 1) {
					this.$Request.get("/app/user/selectUserById").then(res => {
						if (res.code == 0) {
							this.content = res.data.msg ? res.data.msg : '';
						}
					});
				} else {
					this.$Request.getT('/app/message/selectMessageById?id=' + this.id).then(res => {
						if (res.code == 0) {
							this.content = res.data.content;
						}
					});
				}
			},
			save() {
				let that = this;
				this.$queue.showLoading('上传中...')
				if (this.content == '') {
					uni.hideLoading();
					this.$queue.showToast('请输入信息内容！')
					return;
				}
				// 添加常用语  分类传个20吧  state ，再传userId   content内容应该就行
				let userId = this.$queue.getData('userId');
				let data = {
					state: 20,
					userId: userId,
					content: this.content
				}

				if (this.type1 == 0) {
					this.$Request.postJson('/app/message/insertMessage', data).then(res => {
						if (res.code == 0) {
							uni.hideLoading();
							this.$queue.showToast('添加成功！')
							this.content = '';
							setTimeout(d => {
								uni.navigateBack();
							}, 1000);
						} else {
							uni.hideLoading();
							this.$queue.showToast(res.msg)
						}
					});
				} else {
					let data = {
						msg: this.content
					}
					this.$Request.postJson('/app/user/updateUser', data).then(res => {
						if (res.code == 0) {
							uni.hideLoading();
							this.$queue.showToast('添加成功！')
							this.content = '';
							setTimeout(d => {
								uni.navigateBack();
							}, 1000);
						} else {
							uni.hideLoading();
							this.$queue.showToast(res.msg)
						}
					});
				}
			}
		}
	}
</script>

<style lang="scss">
	page {
		background-color: #F5F5F5;
	}

	.bg {
		background-color: #FFFFFF;
	}

	::v-deep.u-modal__content__text {
		text-align: center;
	}
</style>