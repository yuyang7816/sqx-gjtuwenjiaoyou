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
			this.getGuize();
		},
        methods: {
			getGuize(){
				// 平台征友服务条款	1042
				this.$Request.getT('/app/common/type/1042').then(res =>{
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
