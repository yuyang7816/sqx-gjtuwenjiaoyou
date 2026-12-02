<template>
    <view style="line-height: 26px;padding: 32upx;" class="home1">
		<view style="font-size: 28upx;" v-html="content" ></view>
    </view>
</template>

<script>
    export default {
        data() {
            return {
				content:''
			}
        },
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('set.yhczxy')
			})
			this.getGuize();
		},
        methods: {
			getGuize(){
				this.$Request.getT('/app/common/type/959').then(res =>{
					if(res.code === 0){
						this.content = res.data.value;
					}
				});
			}
		}
    }
</script>

<style>
	page{
		background: #FFFFFF;
	}
</style>
