<template>
	<view>
		<!-- #ifdef H5 -->
		<view class=" radius padding"
			style="background:#F7F7F7;position: fixed;top: 0rpx;left: 0; right: 0;z-index: 9;">
		<!-- #endif -->

			<!-- #ifndef H5 -->
			<view class=" radius padding"
				style="background: #F7F7F7;position: fixed;top: 0rpx;left: 0; right: 0;z-index: 9;">
			<!-- #endif -->
				<view class="flex align-center padding-sm" style="background: #FFFFFF;">
					<view class="text-sm " style="color: #999999;width: 100%;">
						{{liaotian}}<text style="color:#ff0000;margin-left: 30rpx;" @click="goTousu()">{{tousu}}</text>
					</view>
				</view>
			</view>

			<view style="width: 100%;padding-bottom:240rpx;padding-top: 280rpx;" @touchstart="hideDrawer">
				<view style="display: flex;flex-direction: column;" v-for="(item,index) in ListItem"
					v-if="item.messageType!=9">
					<view style="margin-top: 15rpx;width: 100%;text-align: center;font-size: 26rpx;color: #999999;"
						v-if="item.createTime">
						{{item.createTime}}
					</view>
					<view v-if="item.userId && userId != item.userId" style="width: 83%;margin-right: 15%;">
						<view class="chat-listitem" style="float: left;margin-left: 10rpx;">
							<view>
								<image @tap="goGuanZhu(item)" :src="item.avatar ? item.avatar : '/static/logo.png'"
									class="chat-listitem-image"></image>
							</view>
							<rich-text class="chat-listitem-textleft" @longpress="copy(item)"
								style="margin-left: 20rpx;" v-if="item.content && item.messageType === 1"
								:nodes="item.content"></rich-text>

							<image @tap="viewImg(item.content)" v-if="item.content && item.messageType === 2"
								@longpress="copy(item)" :src="item.content" mode="aspectFill"
								style="height: 200rpx;width: 200rpx;margin-left: 20rpx;">
							</image>
							<image class="chat-listitem-textleft" @tap="viewImg(item.content)" @longpress="copy(item)"
								v-if="item.content && item.messageType === 4"
								:src="'https://wap.mianyazuju.com/emoji/' +item.content"
								style="height: 80rpx;width: 80rpx;margin-left: 20rpx;"></image>


							<view v-if="item.content && item.messageType === 3"
								class="chat-listitem-textleft bubble voice" :class="playMsgid == index?'play':''"
								@longpress="copy(item)" style="margin-left: 20rpx;display: flex;align-items: center;"
								@tap="playVoice(item.content,index)">
								<image v-if="playMsgid != index" src="../../static/images/msg/laba.png"
									style="width: 35upx;height: 40upx;margin-right: 10rpx;"></image>
								<image v-if="playMsgid == index" src="../../static/images/msg/labagif.gif"
									style="width: 35upx;height: 40upx;margin-right: 10rpx;"></image>

								<view class="length">{{item.voiceLength ? item.voiceLength : 0}}</view>
							</view>

							<view v-if="item.content && item.messageType === 8" class="chat-listitem-textlefts "
								style="margin-left:20rpx">
								<view class="flex align-center padding-sm">
									<image src="../../static/images/msg/wxlogp.png" style="width: 78rpx;height: 77rpx;">
									</image>
									<view class="margin-left-sm flex-sub" v-if="item.wxStatus==1||item.wxStatus==null">
										{{$t('msg.jhwxsfty')}}?
									</view>
									<view class="margin-left-sm flex-sub" v-if="item.wxStatus==2">
										{{byNickName}}{{$t('msg.dwx')}}:
										<view class="text-bold">{{item.content}}</view>
									</view>
									<view class="margin-left-sm flex-sub" v-if="item.wxStatus==3">{{$t('msg.jjjhwx')}}
									</view>
								</view>
								<view class="flex  justify-between " style="padding:10rpx 20rpx 20rpx ;"
									v-if="item.wxStatus==1||item.wxStatus==null">
									<view class="jujue" @click="submitWx(1,item)">{{$t('msg.jj')}}</view>
									<view class="tongyi" @click="submitWx(2,item)">{{$t('msg.ty')}}</view>
								</view>
								<view v-if="item.wxStatus==2" class="copybtn" @click="bindcopy(item.content)">
									{{$t('msg.copywx')}}
								</view>
							</view>

							<view v-if="item.content && item.messageType === 7"
								class="chat-listitem-textleft flex aligin-center ">
								<view class="length">{{$t('msg.sdlw')}}{{item.content.giftName}}</view>
								<image v-if="item.content.giftImg" :src="item.content.giftImg"
									style="width: 40upx;height: 40upx;margin-left: 10rpx;" mode="widthFix"></image>
							</view>
							<view v-if=" item.messageType === 6||item.messageType === 5"
								class="chat-listitem-textleft flex aligin-center ">
								<view v-if="item.messageType === 6">{{$t('index.yuyin')}}</view>
								<view v-if="item.messageType === 5">{{$t('index.shipin')}}</view>
								<view class="length">{{$t('msg.thsc')}}{{item.minute}}:{{item.seconds}}</view>
							</view>

						</view>
					</view>

					<view v-if="item.userId && userId == item.userId" style="width: 83%;margin-left: 15%;">
						<view class="chat-listitem" style="float: right;">

							<rich-text class="chat-listitem-text" @longpress="copy(item)" style="margin-right: 20rpx;"
								v-if="item.content && item.messageType === 1" :nodes="item.content"></rich-text>

							<view v-if="item.content && item.messageType === 8" class="chat-listitem-textlefts "
								style="margin-right:20rpx">
								<view class="flex align-center padding-sm">
									<image src="../../static/images/msg/wxlogp.png" style="width: 78rpx;height: 77rpx;">
									</image>
									<view class="margin-left-sm flex-sub" v-if="item.wxStatus==1||item.wxStatus==null">
										{{$t('msg.jhwxsq')}}
									</view>
									<view class="margin-left-sm flex-sub" v-if="item.wxStatus==2">
										{{byNickName}}{{$t('msg.dwx')}}:
										<view class="text-bold">{{item.byContent}}</view>
									</view>
									<view class="margin-left-sm flex-sub" v-if="item.wxStatus==3">{{$t('msg.dfjjwx')}}
									</view>
								</view>
								<view v-if="item.wxStatus==2" class="copybtn" @click="bindcopy(item.byContent)">
									{{$t('msg.copywx')}}
								</view>

							</view>


							<image @tap="viewImg(item.content)" v-if="item.content && item.messageType === 2"
								@longpress="copy(item)" :src="item.content" mode="aspectFill"
								style="height: 200rpx;width: 200rpx;margin-right: 20rpx;">
							</image>
							<image class="chat-listitem-text" @tap="viewImg(item.content)"
								v-if="item.content && item.messageType === 4" @longpress="copy(item)"
								:src="'https://wap.mianyazuju.com/emoji/' +item.content"
								style="height: 80rpx;width: 80rpx;margin-right: 20rpx;">
							</image>

							<view v-if="item.content && item.messageType === 3" class="chat-listitem-text bubble voice"
								:class="playMsgid == index?'play':''" @longpress="copy(item)"
								style="margin-right: 20rpx;display: flex;align-items: center;"
								@tap="playVoice(item.content,index)">
								<view class="length">{{item.voiceLength ? item.voiceLength : 0}}</view>
								<image v-if="playMsgid != index" src="../../static/images/msg/labaleft.png"
									style="width: 35upx;height: 40upx;margin-left: 10rpx;"></image>
								<image v-if="playMsgid == index" src="../../static/images/msg/labaleft.png"
									style="width: 35upx;height: 40upx;margin-left: 10rpx;"></image>

							</view>
							<view v-if=" item.messageType === 6||item.messageType === 5"
								class="chat-listitem-text flex aligin-center ">
								<view v-if="item.messageType === 6">{{$t('index.yuyin')}}</view>
								<view v-if="item.messageType === 5">{{$t('index.shipin')}}</view>
								<view class="length">{{$t('msg.thsc')}}{{item.minute}}:{{item.seconds}}</view>
							</view>
							<view v-if="item.content && item.messageType === 7"
								class="chat-listitem-text flex aligin-center ">
								<view class="length">{{$t('msg.zslw')}}{{item.content.giftName}}</view>
								<image v-if="item.content.giftImg" :src="item.content.giftImg"
									style="width: 40upx;height: 40upx;margin-left: 10rpx;" mode="widthFix"></image>
							</view>


							<view @tap="goGuanZhu(item)">
								<image :src="imageUrl" class="chat-listitem-image"></image>
							</view>
						</view>
					</view>


				</view>
			</view>

			<!-- 抽屉栏 -->
			<view class="popup-layer" :class="popupLayerClass" @touchmove.stop.prevent="discard">
				<!-- 表情 -->
				<swiper class="emoji-swiper" indicator-active-color="#cccccc" :class="{hidden:hideEmoji}"
					indicator-dots="true" duration="150">
					<swiper-item v-for="(page1,pid) in emojiList" :key="pid">
						<view v-for="(em,eid) in page1" :key="eid" @tap="addEmoji(4,em)">
							<image mode="widthFix" style="width: 48rpx;height: 48rpx;"
								:src="'https://wap.mianyazuju.com/emoji/'+em.url"></image>
						</view>
					</swiper-item>
				</swiper>
				<!-- 更多功能 相册-拍照-红包 -->
				<view class="more-layer" :class="{hidden:hideMore}">
					<view class="list">
						<!-- 上传图片 -->
						<view>
							<view class="box" @click="chooseImage(['album'])">
								<view class="icon tupian2" style="color: #000000;"></view>
							</view>
							<view style="width: 100%;text-align: center;color: #000000;">上传图片</view>
						</view>
						<!-- 常用语 -->
						<view>
							<view class="box" @tap="showChangYongSelect">
								<view class="icon jianpan" style="color: #000000;"></view>
							</view>
							<view style="width: 100%;text-align: center;color: #000000;">常用语句</view>
						</view>
						<!-- 添加常用语或自动回复内容 -->
						<view>
							<view class="box" @tap="goAdd">
								<view class="icon add" style="color: #000000;"></view>
							</view>
							<view style="width: 100%;text-align: center;color: #000000;">添加语句</view>
						</view>
						<view>
							<view class="box" @tap="goHistory">
								<view class="icon chehui" style="color: #000000;"></view>
							</view>
							<view style="width: 100%;text-align: center;color: #000000;">聊天记录</view>
						</view>


						<!-- <view>
							<view class="box" @tap="goHistory">
								<view class="icon chehui" style="color: #000000;"></view>
							</view>
							<view style="width: 100%;text-align: center;">聊天记录</view>
						</view>
						<view class="box" @tap="goHistory">
							<view class="icon other-voice" style="color: #000000;"></view>
						</view>
						<view class="box" @tap="goHistory">
							<view class="icon to" style="color: #000000;"></view>
						</view>
						<view class="box" @tap="handRedEnvelopes"><view class="icon hongbao"></view></view> -->
					</view>
				</view>
			</view>
			<!-- 底部输入栏 -->
			<view class="input-box" :class="popupLayerClass" @touchmove.stop.prevent="discard" :style="{bottom:bottom}">
				<view class="flex">

					<view class="textbox" :style="isVoice ? 'width:100%' : ''">
						<view class="voice-mode" :class="[isVoice?'':'hidden',recording?'recording':'']"
							@touchstart="voiceBegin" @touchmove.stop.prevent="voiceIng" @touchend="voiceEnd"
							@touchcancel="voiceCancel">{{voiceTis}}</view>
						<view class="text-mode" :class="isVoice?'hidden':''">
							<view class="voices">
								<view class="icon" :class="isVoice?'jianpan':'yuyin'" @tap.stop="switchVoice"></view>
							</view>
							<view class="box">
								<editor id="editor" class="ql-container" :placeholder="$t('msg.plaxx')+'...'"
									show-img-size show-img-toolbar show-img-resize @statuschange="onStatusChange"
									:read-only="readOnly" @ready="onEditorReady" @focus="textareaFocus"
									@input="inputCont" @blur="inputBindBlur">
								</editor>
							</view>

						</view>
					</view>
					<!-- H5下不能录音，输入栏布局改动一下 -->
					<view class="voice" v-if="isVoice">
						<view class="icon" :class="isVoice?'jianpan':'yuyin'" @tap.stop="switchVoice"></view>
					</view>

					<view class="send" :class="isVoice?'hidden':''" @tap='$u.throttle(setChatSave(1), 900)'>
						<view class="btn">{{$t('msg.save')}}</view>
					</view>
				</view>
				<view class="action flex justify-between align-center margin-top-sm">
					<view class="em" @tap="chooseEmoji">
						<view class="icon biaoqing"></view>
					</view>
					<view class="em" @click="showWx = true">
						<image src="../../static/images/msg/wxhao.png" style="width: 56rpx;height:48rpx"></image>
					</view>
					<view class="em" @tap="submit" v-if="ChatPriceObj&&ChatPriceObj.videoChatPrice">
						<image src="../../static/images/msg/ypin.png" style="width: 44rpx;height:45rpx"></image>
					</view>

					<view class="em" @tap="openGift">
						<image src="../../static/images/msg/liwu.png" style="width: 51rpx;height:54rpx"></image>
					</view>
					<view class="em" @click="chooseImage(['album'])">
						<image src="../../static/images/msg/photo.png" style="width: 48rpx;height:42rpx"></image>
					</view>
				</view>
			</view>
			<!-- 输入框下面的标签 -->

			<!-- 录音UI效果 -->
			<view class="record" :class="recording?'':'hidden'">
				<view class="ing" :class="willStop?'hidden':''">
					<view class="icon luyin2"></view>
				</view>
				<view class="cancel" :class="willStop?'':'hidden'">
					<view class="icon chehui"></view>
				</view>
				<view class="tis" :class="willStop?'change':''">{{recordTis}}</view>
			</view>




			<u-picker :show="showChangYong" title="常用词语" :columns="changYongList" keyName="label" @confirm="selConfirm"
				@cancel="showChangYong = false"></u-picker>


			<!-- 礼物弹框 -->
			<giftPopup :giftShow="giftShow" v-if="giftShow" :giftList="giftList" :money="money" @close="closes"
				:categoryHeight="categoryHeight" :TabCurr="TabCurr" @click="bindGift" :giftTit="giftTit"></giftPopup>

			<u-popup :show="isShowTipImg" zIndex="99999999" mode="top">
				<view class="tips">
					{{$t('qx.xiing')}}
				</view>
			</u-popup>

			<u-popup :show="isShowTipImgs" zIndex="99999999" mode="top">
				<view class="tips">
					{{$t('qx.yy')}}
				</view>
			</u-popup>

			<u-popup :show="showAction" @close="showAction = false" mode="bottom" round="24" bgColor="transparent">
				<view class="popupbot">
					<view class="tut" @click="goVoice(1)" v-if="ChatPriceObj.isVideoChat==1">
						{{$t('pal.shipinth')}}({{ChatPriceObj.videoChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}})
					</view>
					<view class="tut" @click="goVoice(2)" v-if="ChatPriceObj.isVoiceChat==1">
						{{$t('pal.yuyinth')}}({{ChatPriceObj.voiceChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}})
					</view>
					<view class="tutqx" @click="showAction = false">{{$t('index.qx')}}</view>
				</view>
			</u-popup>

			<u-popup :show="show" @close="show = false" mode="center" round="24" bgColor="transparent">
				<view class="popupshow">
					<view class="popupbox">
						<view class="title">{{$t('rz.title')}}</view>
						<!-- 关闭按钮 -->
						<view class="close" @click="show = false">
							<image src="../../static/images/jiaoyou/close.png"></image>
						</view>
						<view class="tit">{{$t('rz.plasq')}}</view>
						<view class="btn" @click="goRenzheng">{{$t('rz.qrsm')}}</view>
					</view>
				</view>
			</u-popup>
			<u-popup :show="shows" @close="shows = false" mode="center" round="24" bgColor="transparent">
				<view class="popupshow">
					<view class="popupbox">
						<view class="title">{{$t('rz.title')}}</view>
						<!-- 关闭按钮 -->
						<view class="close" @click="shows = false">
							<image src="../../static/images/jiaoyou/close.png"></image>
						</view>
						<view class="tit">{{$t('rz.plabjj')}}</view>
						<view class="btn" @click="goRenzheng">{{$t('rz.cxsm')}}</view>
					</view>
				</view>
			</u-popup>


			<u-popup :show="showSp" @close="showSp = false" mode="center" round="24" bgColor="transparent">
				<view class="popupshow">
					<view class="popupbox">
						<view class="title">{{$t('pal.thts')}}</view>
						<!-- 关闭按钮 -->
						<view class="close" @click="showSp = false">
							<image src="../../static/images/jiaoyou/close.png"></image>
						</view>
						<view class="tit"> {{$t('pal.yebz')}}{{ChatPrice}}{{$t('index.bi')}}/({{$t('index.fz')}})</view>
						<view class="redjb">{{$t('pal.dqsy')}}{{money}}{{$t('index.bi')}}</view>
						<view class="btn" @click="goNav('/my/wallet/chongzhi',1)">{{$t('pal.qcz')}}</view>
					</view>
				</view>
			</u-popup>

			<u-popup :show="showUserxy" @close="showUserxy = false" mode="center" round="24" bgColor="transparent">
				<view class="popupshow">
					<view class="popupbox">
						<view class="title">{{$t('pal.yhth')}}</view>
						<!-- 关闭按钮 -->
						<view class="close" @click="showUserxy = false">
							<image src="../../static/images/jiaoyou/close.png"></image>
						</view>
						<view class="tits" v-html="contentValue"></view>
						<view class="xiytit">{{$t('pal.rnty')}}<text
								@click="goNav('/my/setting/thxy')">《{{$t('pal.thxy')}}》</text>，
							{{$t('pal.tysy')}}。
						</view>
						<view class="btn" @click="checkboxChange(1)">{{$t('pal.ydty')}}</view>
						<view class="notu" @click="checkboxChange(2)">{{$t('pal.bty')}}</view>
					</view>
				</view>
			</u-popup>

			<!-- 交换微信号弹框 -->
			<u-popup :show="showWx" @close="showWx = false" mode="center" round="24" bgColor="transparent">
				<view class="popupshow">
					<view class="popupbox">
						<view class="title">{{$t('msg.wxh')}}</view>
						<!-- 关闭按钮 -->
						<view class="close" @click="showWx = false">
							<image src="../../static/images/jiaoyou/close.png"></image>
						</view>
						<view class="inputbox">
							<u--input :placeholder="$t('msg.plawsh')" border="none" v-model="Wxvalue"
								@change="change"></u--input>
						</view>

						<view class="btn" @tap='$u.throttle(setChatSave(8), 900)'>{{$t('msg.save')}}</view>
					</view>
				</view>
			</u-popup>


			<u-popup :show="showByWx" @close="showByWx = false" mode="center" round="24" bgColor="transparent">
				<view class="popupshow">
					<view class="popupbox">
						<view class="title">{{$t('msg.wxh')}}</view>
						<!-- 关闭按钮 -->
						<view class="close" @click="showByWx = false">
							<image src="../../static/images/jiaoyou/close.png"></image>
						</view>
						<view class="inputbox">
							<u--input :placeholder="$t('msg.plawsh')" border="none" v-model="Wxvalue"
								@change="change"></u--input>
						</view>

						<view class="btn" @tap='submitWxs()'>{{$t('msg.save')}}</view>
					</view>
				</view>
			</u-popup>

			<!-- 申请(摄像头)权限，便于您使用该功能视频通话 -->
			<u-popup :show="isShowTipsImg" zIndex="99999999" mode="top">
				<view class="tips">
					{{$t('qx.sxt')}}
				</view>
			</u-popup>

			<!-- 申请(麦克风)权限，便于您使用该功能语音通话 -->
			<u-popup :show="isShowTipsImgs" zIndex="99999999" mode="top">
				<view class="tips">
					{{$t('qx.mkf')}}
				</view>
			</u-popup>
		</view>
</template>

<script>
	import configdata from '@/common/config.js';
	// #ifdef H5
	var recorder; // 定义一个MediaRecorder对象
	var stream; //定义一个音频流的对象
	var chunks = []; // 定义一个用于存储音频数据片段的数组
	// #endif
	export default {
		data() {
			return {
				isShowTipImg: false,
				isShowTipImgs: false,
				bottom: '0px',

				currentPageindex: 0,
				categoryHeight: '300rpx',
				recordLength: 0,
				initPoint: {
					identifier: 0,
					Y: 0
				},
				showChangYong: false,
				changYongList: [],
				//播放语音相关参数
				AUDIO: uni.createInnerAudioContext(),
				playMsgid: null,
				VoiceTimer: null,

				//文字消息
				textMsg: '',
				//消息列表
				isHistoryLoading: false,
				scrollAnimation: false,
				scrollTop: 0,
				scrollToView: '',
				msgList: [],
				msgImgList: [],
				myuid: 0,

				//录音相关参数
				// #ifndef H5
				//H5不能录音
				RECORDER: uni.getRecorderManager(),
				// #endif
				isVoice: false,
				voiceTis: '', //按住 说话
				recordTis: "", //手指上滑 取消发送
				recording: false,
				willStop: false,
				initPoint: {
					identifier: 0,
					Y: 0
				},
				recordTimer: null,
				recordLength: 0,

				//播放语音相关参数
				AUDIO: uni.createInnerAudioContext(),
				playMsgid: null,
				VoiceTimer: null,
				// 抽屉参数
				popupLayerClass: '',
				// more参数
				hideMore: true,

				//播放语音相关参数
				blobData: '',
				voicePaths: '',
				voicePath: '',

				//表情定义
				hideEmoji: true,
				emojiList: [],
				connected: false,
				connecting: false,
				msg: false,
				type4: [],
				listRight: {
					chat: {
						userHead: ""
					},
					content: "",
					messageType: 1,
					type: 1
				},
				content: '',
				chatId: '',
				type: 1,
				ListItem: [],
				index: 0,
				page: 1,
				size: 100,
				byUserId: 0,
				imageUrl: '/static/logo.png',
				chatConversationId: 0,
				userId: 0,
				byNickName: '',
				countDown: '',

				show: false,
				tousu: '',
				liaotian: '',
				contentt: '',
				showhd: false, //是否显示活动选择
				list: [], //活动列表
				page: 1,
				limit: 10,

				money: 0,
				giftList: [],
				TabCurr: 0,
				giftShow: false,
				currentPageindex: 0,
				categoryHeight: '320rpx',
				giftTit: '', //快来给Ta送个小礼物吧~
				isGift: '否',
				iosShangjia: '否',
				nodes: [],
				readOnly: false,
				formats: {},
				isEmoj: false,
				hideKeyboardTime: '',
				showAction: false,

				showSp: false,
				showUserxy: false, //通话协议弹框
				isCheck: false, //是否同意通话协议
				contentValue: '', //通话协议
				ChatPrice: 0, //通话弹框余额不足  当前所需金币
				ChatPriceObj: {}, //用户资料信息
				show: false, //未认证弹框
				shows: false, //认证已被拒绝弹框
				showWx: false, //申请微信号弹框
				Wxvalue: '', //微信号
				showByWx: false, //同意交换微信号弹框
				olditem: {}, //存储同意消息的消息id
				isBtn: false,
				giftItem: {},
				giftId: '',

				isShowTipsImg: false,
				isShowTipsImgs: false
			};
		},
		computed: {
			showMsg() {
				if (this.connected) {
					if (this.msg) {
						// return '收到消息：' + this.msg
						return this.$t('msg.sdxx') + ':' + this.msg
					} else {
						// return '等待接收消息'
						return this.$t('msg.ddxx')
					}
				} else {
					// return '尚未连接'
					return this.$t('msg.swlj')
				}
			}
		},
		onUnload() {
			uni.closeSocket()
			uni.hideLoading()
			// uni.offKeyboardHeightChange(); //取消监听键盘高度变化事件，避免内存消耗
		},
		onLoad(d) {
			if (d.byNickName) {
				uni.setNavigationBarTitle({
					title: this.byNickName
				})
			} else {
				uni.setNavigationBarTitle({
					title: this.$t('zy.chat')
				})
			}
			this.voiceTis = this.$t('msg.azsh'); //	按住 说话
			this.recordTis = this.$t('msg.shqxfs'); //手指上滑 取消发送
			this.giftTit = this.$t('bi.lwtit'); //快来给TA送小礼物吧~

			this.iosShangjia = this.$queue.getData('iosShangjia');
			this.isGift = this.$queue.getData('isGift');
			this.userId = this.$queue.getData('userId');
			this.connect();

			this.byNickName = d.byNickName;
			this.byUserId = d.byUserId;
			this.getByUserInfo();
			this.getUserInfo();
			this.getgift()

			if (d.chatConversationId) {
				this.chatConversationId = d.chatConversationId;
			}

			let image_url = this.$queue.getData('avatar');
			if (image_url && image_url !== 'undefined') {
				this.imageUrl = image_url;
			} else {
				this.imageUrl = '/static/logo.png';
			}

			//语音自然播放结束
			this.AUDIO.onEnded((res) => {
				this.playMsgid = null;
			});
			// #ifndef H5
			//录音开始事件
			this.RECORDER.onStart((e) => {
				this.recordBegin(e);
			})
			//录音结束事件
			this.RECORDER.onStop((e) => {
				this.recordEnd(e);
			})
			// #endif
		},
		onShow() {
			if (this.chatConversationId) {
				this.getTimeOrListItem1();
			} else {
				this.insertChat();
			}
			//投诉配置
			this.$Request.getT('/app/common/type/615').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.tousu = res.data.value
					}
				}
			});
			//聊天配置
			this.$Request.getT('/app/common/type/614').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.liaotian = res.data.value
					}
				}
			});
			this.bottom = 0
			this.keyboardHeightChange()
			this.setEmoList()
			this.getChangYong();
			this.getMoney()
			if (this.connected || this.connecting) {

			} else {
				this.connect();
			}

		},
		onBackPress() {
			this.AUDIO.stop();
			this.playMsgid = null;
		},
		onHide() {
			this.AUDIO.stop();
			this.playMsgid = null;
			this.connected = false
			this.connecting = false
			uni.closeSocket()
		},
		methods: {
			// 复制微信号
			bindcopy(value) {
				let that = this
				uni.setClipboardData({
					data: value, //要被复制的内容
					success: () => { //复制成功的回调函数
						uni.showToast({ //提示
							title: that.$t('index.copyok') //'复制成功'
						})
					}
				});
			},
			submitWxs() {
				if (!this.Wxvalue) {
					uni.showToast({
						title: this.$t('msg.plawsh'), //'请输入微信号',
						icon: 'none'
					})
					return
				}
				let data = {
					chatContentId: this.olditem.chatContentId,
					wxStatus: 2,
					byContent: this.Wxvalue
				}
				this.$Request.postT("/app/chat/updateChatWx", data).then(ret => {
					if (ret.code == 0) {
						this.showByWx = false
						this.setChatSave(9)
					}
				});
			},
			// 交换微信按钮 type 1 拒绝 2 同意
			submitWx(type, item) {
				this.isBtn = true
				if (type == 2) {
					this.showByWx = true
					this.olditem = item
				} else {
					let data = {
						chatContentId: item.chatContentId,
						wxStatus: 3
					}
					this.$Request.postT("/app/chat/updateChatWx", data).then(ret => {
						if (ret.code == 0) {
							this.setChatSave(9)
						}
					});
				}
			},
			change(e) {
				console.log(e)
			},
			// 点击拨打电话  //index 1 视频 2语音
			goVoice(index) {
				// #ifdef APP
				if (index == 1) {
					// 在弹出选择弹框之前先判断一下是否获取了摄像头权限
					const sysInfo = uni.getSystemInfoSync()
					if (sysInfo.osName == 'ios') { //ios
					} else { //安卓
						var Manifest = plus.android.importClass("android.Manifest");
						var MainActivity = plus.android.runtimeMainActivity();
						let flag = MainActivity.checkSelfPermission(Manifest.permission.CAMERA)
						if (flag == -1) { //没有授权
							this.isShowTipsImg = true
							plus.android.requestPermissions(['android.permission.CAMERA'], (success) => {
								this.isShowTipsImg = false
							}, (err) => {
								this.isShowTipsImg = false
							})
							return
						} else {
							this.isShowTipsImg = false
						}

					}
				} else {
					// 在弹出选择弹框之前先判断一下是否获取了麦克风权限
					const sysInfo = uni.getSystemInfoSync()
					if (sysInfo.osName == 'ios') { //ios
					} else { //安卓
						var Manifest = plus.android.importClass("android.Manifest");
						var MainActivity = plus.android.runtimeMainActivity();
						let flag = MainActivity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
						if (flag == -1) { //没有授权
							this.isShowTipsImgs = true
							plus.android.requestPermissions(['android.permission.RECORD_AUDIO'], (success) => {
								this.isShowTipsImgs = false
							}, (err) => {
								this.isShowTipsImgs = false
							})
							return
						} else {
							this.isShowTipsImgs = false
						}

					}
				}
				// #endif

				// focusedUserId 对方的userId  messageType 5视频通话 6语音通话
				let ChatPrice = index == 1 ? this.ChatPriceObj.videoChatPrice : this.ChatPriceObj.voiceChatPrice

				let messageType = index == 1 ? 5 : 6
				if (ChatPrice > this.money) {
					this.ChatPrice = index == 1 ? this.ChatPriceObj.videoChatPrice : this.ChatPriceObj.voiceChatPrice
					this.showAction = false
					this.showSp = true
					return
				}
				let byUserId = this.ChatPriceObj.userId
				let data = {
					focusedUserId: byUserId,
					messageType: messageType,
					userId: this.$queue.getData('userId'),
					voiceChatPrice: this.ChatPriceObj.videoChatPrice,
					videoChatPrice: this.ChatPriceObj.voiceChatPrice
				}
				this.$Request.postJson('/app/chat/insertChatConversationByChatVideo', data).then(red => {
					if (red.code == 0) {
						this.showAction = false
						// #ifdef APP
						uni.setStorageSync('isDial', true) //跳转通话页面  做标识  true 已跳转 false 未跳转
						uni.setStorageSync('videoStatus', 1)
						uni.navigateTo({
							url: '/package/pages/game/Voice?byUserId=' + byUserId + '&ChatPrice=' +
								ChatPrice + '&chatContentId=' + red.data.chatContentId + '&messageType=' +
								red.data.messageType + '&isUser=1' + '&chatConversationId=' + red.data
								.chatConversationId

						})
						// #endif
						// #ifdef H5
						//isRol: 1:发起人 2:被邀请人
						uni.navigateTo({
							url: '/package/pages/game/Voice?byUserId=' + byUserId +
								'&ChatPrice=' +
								ChatPrice + '&chatContentId=' + red.data.chatContentId +
								'&isRol=1&messageType=' + red.data.messageType + '&chatConversationId=' +
								red.data
								.chatConversationId,
							success() {
								uni.setStorageSync('isDial', true)
								uni.setStorageSync('videoStatus', 1)

							}
						})
						// #endif
					} else {
						if (red.code == 501) {
							this.closeRoom(red.data)
						} else {
							uni.showToast({
								title: red.msg,
								icon: 'none'
							})
						}
					}
				})
			},
			closeRoom(chatContentId) {
				let data = {
					videoStatus: 5,
					chatContentId: chatContentId
				}
				data.voiceLength = 0 //秒数
				data.minute = 0 //分钟数

				// 通话状态 1申请中 2通话中 3已取消 4已拒绝  5已结束
				this.$Request.postT("/app/chat/updateChatContent", data)
					.then(res => {
						if (res.code == 0) {
							uni.setStorageSync('isDial', false)

						}
					});
			},
			// 跳转实名认证
			goRenzheng() {
				this.show = false
				uni.navigateTo({
					url: '/my/renzheng/index'
				})
			},
			checkboxChange(type) { //协议点击事件 type 1同意  2拒绝
				if (type == 1) {
					this.isCheck = true
				}
				this.showUserxy = false
				if (type == 1) {
					this.showAction = true
				}

			},
			// 打开视频 语音弹框选择
			openVidro() {
				if (!this.isCheck) {
					this.showUserxy = true
					return
				}
				this.showAction = true
			},
			submit() {
				this.$Request.get("/app/user/selectUserById").then(ret => {
					if (ret.code == 0) {
						if (ret.data.isAuthentication == 1) { //1 已实名
							this.openVidro()
						} else {
							this.$Request.get("/app/userCertification/queryInsert").then(red => {
								if (red.code == 0) {
									if (red.data) {
										if (red.data.status == 0) { //待审核
											uni.showToast({
												title: this.$t('rx.shez'), //'实名认证审核中，请等待通过',
												icon: 'none'
											})
											return
										}
										if (red.data.status == 2) { //已拒绝
											this.shows = true
											return
										}
									} else {
										this.show = true
									}
								}
							});
						}
					}
				});
			},
			onStatusChange(e) {
				const formats = e.detail
				this.formats = formats
			},
			onEditorReady() {
				// #ifdef MP-BAIDU
				this.editorCtx = requireDynamicLib('editorLib').createEditorContext('editor');
				// #endif

				// #ifdef APP-PLUS || MP-WEIXIN || H5
				uni.createSelectorQuery().select('#editor').context((res) => {
					// console.log(res,'9999999999')
					this.editorCtx = res.context
				}).exec()
				// #endif
			},
			setEmoList() {
				let bqbNumber = this.$queue.getData('bqbNumber') ? this.$queue.getData('bqbNumber') : 0;
				bqbNumber = parseInt(bqbNumber);
				this.emojiList = [];
				let dataList = [];
				for (var i = 1; i <= bqbNumber; i++) {
					let data = {}
					data.url = i + '.gif';
					data.alt = '[' + this.$t('msg.bq') + i + ']';
					dataList.push(data)
					if (dataList.length == 24) {
						this.emojiList.push(dataList);
						dataList = [];
					}
				}
			},
			bindGift(option) {
				console.log(option)
				if (option.index == 1) {
					uni.navigateTo({
						url: '/my/wallet/chongzhi'
					})
					this.giftShow = false
				} else if (option.index == 2) {
					// 选中礼物
					this.TabCurr = option.item.giftId
				} else if (option.index == 3) {
					//赠送礼物
					this.giftId = option.item.giftId
					this.giftItem = option.item
					this.giveGift()
				}
			},
			// 赠送礼物
			giveGift() {
				let data = {
					giftId: this.giftId,
					userId: this.byUserId,
					sendUserId: this.$queue.getData('userId')
				}
				this.$Request.postJson('/app/gift/sendGift', data).then(res => {
					if (res.code == 0) {
						setTimeout(d => {
							this.getMoney()
							uni.hideLoading();
							this.setChatSave(7)
						}, 100);

					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg)
					}
				});

			},
			closes() {
				this.giftShow = false
			},
			// 获取礼物列表
			getgift() {
				this.$Request.getT("/app/gift/selectGiftList", {
					status: 1
				}).then(res => {
					if (res.code == 0) {
						if (res.data.length > 0) {
							var datanew = this.chunk(res.data, 8)
							this.giftList = datanew;
							if (res.data.length > 4) {
								this.categoryHeight = "480rpx"
							} else {
								this.categoryHeight = "240rpx"
							}
						} else {
							var datanew = this.chunk(this.giftList, 8)
							this.giftList = datanew;
						}
					}
				});
			},
			// 打开礼物
			openGift() {
				this.giftShow = true
			},
			// 监听键盘高度事件
			keyboardHeightChange() {
				uni.onKeyboardHeightChange((res) => { //监听键盘高度变化
					if (res !== 0) {
						this.bottom = `${res ?  res : 0 }rpx`;
					}
				})
			},
			getByUserInfo() {
				this.$Request.getT("/app/userIssue/selectUserIssueDetailsByUserIds?userId=" + this.byUserId).then(res => {
					if (res.code == 0 && res.data) {
						this.ChatPriceObj = res.data
					}
				});
			},
			getUserInfo() {
				this.$Request.getT("/app/user/selectUserByUserId?userId=" + this.byUserId).then(res => {
					if (res.code == 0) {
						if (res.data.status && res.data.status == 2) {
							uni.showModal({
								showCancel: false,
								title: this.$t('modalTitle.wxts'),
								content: this.$t('msg.yhyc') + '！', //该用户违反平台规则已被封号，请勿转账，谨防被骗
								cancelText: this.$t('index.qx'),
								confirmText: this.$t('index.sure'),
							});
						} else {
							if (res.data.risk && res.data.risk == 1) {
								uni.showModal({
									showCancel: false,
									title: this.$t('modalTitle.wxts'),
									cancelText: this.$t('index.qx'),
									confirmText: this.$t('index.sure'),
									content: this.$t('msg.fxzh') + '！', //该账号是风险账号，请勿转账，谨防被骗
								});
							}
						}


					}
				});
			},
			// 我的余额
			getMoney() {
				this.$Request.get("/app/coin/userBlanace").then(res => {
					if (res.code == 0 && res.data) {
						this.money = res.data.coinBalance
					}
				});
			},
			// 传进数组和指定个数，进行拆分
			chunk: function(array, size) {
				//获取数组的长度，如果你传入的不是数组，那么获取到的就是undefined
				const length = array.length
				//判断不是数组，或者size没有设置，size小于1，就返回空数组
				if (!length || !size || size < 1) {
					return []
				}
				//核心部分
				let index = 0 //用来表示切割元素的范围start
				let resIndex = 0 //用来递增表示输出数组的下标

				//根据length和size算出输出数组的长度，并且创建它。
				let result = new Array(Math.ceil(length / size))
				//进行循环
				while (index < length) {
					//循环过程中设置result[0]和result[1]的值。该值根据array.slice切割得到。
					result[resIndex++] = array.slice(index, (index += size))
				}
				//输出新数组
				return result
			},

			// 打赏礼物
			binddaS(item) {
				this.TabCurr = item.giftId
			},
			scroll: function(e) {
				// console.log(e)
				this.old.scrollTop = e.detail.scrollTop
			},
			goNav(url, type) {
				if (type == 1) {
					this.showSp = false
				}
				uni.navigateTo({
					url
				})
			},
			// 去投诉
			goTousu() {
				uni.navigateTo({
					url: '/my/order/complain?byUserId=' + this.byUserId
				})
			},
			showChangYongSelect() {
				this.showMore();
				this.showChangYong = !this.showChangYong;
			},
			selConfirm(e) {
				this.content = e.value[0].label;
				this.showChangYong = false
				this.setChatSave(1);
			},
			getChangYong() {
				this.$Request.getT('/app/message/selectMessageByUserId?page=1&limit=100&state=20')
					.then(res => {
						if (res.code == 0) {
							this.changYongList = [];
							let arr = []
							res.data.list.forEach(d => {
								let data = {
									label: d.content,
									value: d.id
								}
								arr.push(data);
							});
							this.changYongList.push(arr);
						}
					});
			},
			goGuanZhu(item) {
				this.hideDrawer();
				//去关注页面
				uni.navigateTo({
					url: '/my/gird/zhuye?userId=' + item.userId
				});
			},
			//添加常用语/自动回复
			goAdd() {
				this.showMore();
				uni.navigateTo({
					url: '/pages/msg/addmsg'
				});
			},
			goHistory() {
				this.showMore();
				uni.navigateTo({
					url: '/pages/msg/chathistory?chatConversationId=' + this.chatConversationId
				});
			},
			insertChat() {
				let userId = this.$queue.getData('userId');
				let data = {
					focusedUserId: this.byUserId,
					userId: userId
				}
				this.$Request.postJson('/appChat/insertChatConversation', data).then(res => {
					if (res.code == 0 && res.data) {
						this.chatConversationId = res.data.chatConversationId;
						this.getTimeOrListItem1();
					}
				});
			},
			//更多功能(点击+弹出)
			showMore() {
				this.isVoice = false;
				this.hideEmoji = true;
				if (this.hideMore) {
					this.hideMore = false;
					this.openDrawer();
				} else {
					this.hideDrawer();
				}
			},
			// 打开抽屉
			openDrawer() {
				this.popupLayerClass = 'showLayer';
			},
			// 隐藏抽屉
			hideDrawer() {
				this.popupLayerClass = '';
				setTimeout(() => {
					this.hideMore = true;
					this.hideEmoji = true;
				}, 150);
			},
			// 选择表情
			chooseEmoji() {
				this.isEmoj = true
				this.hideMore = true;
				if (this.hideEmoji) {
					this.hideEmoji = false;
					this.openDrawer();
				} else {
					this.hideDrawer();
				}
			},

			//添加表情
			addEmoji(index, em) {
				let onlinePath = 'https://wap.mianyazuju.com/emoji/'
				let imgstr = onlinePath + em.url;
				let that = this
				this.editorCtx.insertImage({
					src: imgstr,
					width: 28,
					height: 28,
					alt: '图像',
					success: function() {
						console.log('insert image success')
					}
				})
			},
			inputBindBlur(e) {
				this.bottom = 0
				// #ifndef APP
				e.detail.html = e.detail.html.replaceAll('<br>', "")
				// #endif
				if (e.detail.html != '<p><br></p>') {
					this.content = e.detail.html
				}
			},
			// 编辑器内容改变时触发，detail = {html, text, delta}
			inputCont(e) {
				// #ifndef APP
				e.detail.html = e.detail.html.replaceAll('<br>', "")
				// #endif
				if (e.detail.html != '<p><br></p>') {
					this.content = e.detail.html
				}
				// console.log(e.detail.html, 'inputCont')
			},
			//获取焦点，如果不是选表情ing,则关闭抽屉
			textareaFocus(e) {

				if (this.popupLayerClass == 'showLayer' && this.hideMore == false) {
					this.hideDrawer();

				}

			},
			//替换表情符号为图片
			replaceEmoji(str) {
				let replacedStr = str.replace(/\[([^(\]|\[)]*)\]/g, (item, index) => {
					for (let i = 0; i < this.emojiList.length; i++) {
						let row = this.emojiList[i];
						for (let j = 0; j < row.length; j++) {
							let EM = row[j];
							// console.log("表情: " + EM.alt,item);
							if (EM.alt == item) {
								//在线表情路径，图文混排必须使用网络路径，请上传一份表情到你的服务器后再替换此路径 
								//比如你上传服务器后，你的100.gif路径为https://www.xxx.com/emoji/100.gif 则替换onlinePath填写为https://www.xxx.com/emoji/
								let onlinePath = 'https://wap.mianyazuju.com/emoji/'
								let imgstr = '<img src="' + onlinePath + EM.url +
									'" style="width:40rpx;height:40rpx;">';
								return imgstr;
							}
						}
					}
				});
				return '<div style="">' + replacedStr + '</div>';
			},
			// 播放语音
			playVoice(msg, index) {
				this.playMsgid = index;
				console.log(msg[0])
				this.AUDIO.src = msg[0];

				this.$nextTick(function() {
					this.AUDIO.play();
				});
			},
			// 录音开始
			voiceBegin(e) {
				let that = this
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission
						.RECORD_AUDIO)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTipImgs = true
						plus.android.requestPermissions([
							'android.permission.RECORD_AUDIO'
						], (success) => {
							that.isShowTipImgs = false
						}, (err) => {
							that.isShowTipImgs = false
						})
						return
					} else {
						that.isShowTipImgs = false
					}

				}
				// #endif

				// #ifdef H5
				if (stream) {
					stream.getTracks().forEach((track) => track.stop())
					stream = null
				}
				if (recorder) {
					recorder = null
				}
				that.recordLength = 0
				that.voicePaths = '';
				that.voicePath = '';
				that.startRecord()
				// #endif

				if (e.touches.length > 1) {
					return;
				}
				that.initPoint.Y = e.touches[0].clientY;
				that.initPoint.identifier = e.touches[0].identifier;

				// #ifndef H5
				that.RECORDER.start({
					format: "mp3"
				}); //录音开始,
				// #endif

			},
			//开始录音
			startRecord: async function() {

				let _this = this
				// 获取麦克风音频数据流
				stream = await navigator.mediaDevices.getUserMedia({
					audio: true
				})
				// 初始化MediaRecorder对象
				recorder = new MediaRecorder(stream);
				// 将 stream 转成 blob 来存放
				recorder.ondataavailable = (blobEvent) => {
					chunks.push(blobEvent.data);
				}
				// 停止时生成预览的 blob url
				recorder.onstop = () => {
					const blob = new Blob(chunks, {
						type: 'audio/mp3'
					})
					// const mediaUrl = URL.createObjectURL(blob);
					_this.voicePaths = blob;
					_this.blobData = blob;

				}
				recorder.start();
				_this.recordBegin()
			},
			//录音开始UI效果
			recordBegin(e) {
				this.recording = true;
				this.voiceTis = this.$t('msg.skjs'); //'松开 结束'
				this.recordLength = 0;
				this.recordTimer = setInterval(() => {
					this.recordLength++;
				}, 1000)
			},
			// 录音被打断
			voiceCancel() {
				this.recording = false;
				this.voiceTis = this.$t('msg.azsh'); //	按住 说话
				this.recordTis = this.$t('msg.shqxfs'); //手指上滑 取消发送
				this.willStop = true; //不发送录音
				this.RECORDER.stop(); //录音结束
			},
			// 录音中(判断是否触发上滑取消发送)
			voiceIng(e) {
				if (!this.recording) {
					return;
				}
				let touche = e.touches[0];
				//上滑一个导航栏的高度触发上滑取消发送
				if (this.initPoint.Y - touche.clientY >= uni.upx2px(100)) {
					this.willStop = true;
					this.recordTis = this.$t('msg.skshqxfs'); //'松开手指 取消发送'
				} else {
					this.willStop = false;
					this.recordTis = this.$t('msg.shqxfs'); //手指上滑 取消发送
				}
			},
			// 结束录音
			voiceEnd(e) {
				if (!this.recording) {
					return;
				}
				this.recording = false;
				this.voiceTis = this.$t('msg.azsh'); //	按住 说话
				this.recordTis = this.$t('msg.shqxfs'); //手指上滑 取消发送
				//原生录音停止
				// #ifdef H5
				//停止录音

				if (recorder.state != "inactive") {
					recorder.stop();
				}
				//把音频流也停止掉
				stream.getTracks().forEach((track) => track.stop())


				this.uplodMp3(this.voicePaths);
				// #endif

				// #ifndef H5
				this.RECORDER.stop(); //录音结束
				// #endif

			},
			//录音结束(回调文件)
			recordEnd(e) {
				clearInterval(this.recordTimer);
				if (!this.willStop) {

					uni.showLoading({
						title: this.$t('loadingText.fsz') //'发送中'
					});
					let msg = {
						length: 0,
						url: e.tempFilePath
					}
					let min = parseInt(this.recordLength / 60);
					let sec = this.recordLength % 60;
					min = min < 10 ? '0' + min : min;
					sec = sec < 10 ? '0' + sec : sec;
					msg.length = min + ':' + sec;
					// console.log('msg.length___:' + msg.length)
					uni.uploadFile({ // 上传接口
						url: this.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
						filePath: e.tempFilePath,
						name: 'file',
						success: (uploadFileRes) => {
							uni.hideLoading();
							let url = JSON.parse(uploadFileRes.data)
							if (url.code == 0) {
								this.content = url.data;
								this.setChatSave(3, msg.length);
							} else {
								uni.showToast({
									title: url.msg,
									icon: 'none'
								})
							}

						}
					});
				}
				this.willStop = false;
			},
			//上传mp3格式的音频
			uplodMp3(recordPath) {
				let _this = this;
				clearInterval(_this.recordTimer);
				if (!_this.willStop) {
					// that.$queue.showLoading('发送中...')
					uni.showLoading({
						title: _this.$t('loadingText.lyscz') + '...' //录音上传中
					})
					let msg = {
						length: 0,
						url: recordPath
					}
					let min = parseInt(_this.recordLength / 60);
					let sec = _this.recordLength % 60;
					min = min < 10 ? '0' + min : min;
					sec = sec < 10 ? '0' + sec : sec;
					if (_this.recordLength % 60 > 1) {
						msg.length = min + ':' + sec;
						// console.log('msg.length___:' + msg.length)
						setTimeout(function() {
							uni.uploadFile({ // 上传接口
								url: _this.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								// url: 'https://wap.mianyazuju.com/sqx_fast/alioss/uploads', //真实的接口地址
								file: _this.blobData,
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									_this.content = JSON.parse(uploadFileRes.data).data;
									_this.setChatSave(3, msg.length);

								}
							});
						}, 1000)
					} else {
						// _this.$queue.showToast('语音要大于一秒才可以发送！')
						uni.showToast({
							title: _this.$t('msg.yydyyx'),
							icon: 'none'
						})
					}
				}
				_this.willStop = false;
			},
			// 切换语音/文字输入
			switchVoice() {
				this.hideDrawer();
				this.isVoice = this.isVoice ? false : true;
			},
			copy(e) {
				let chatContentId = e.chatContentId
				let that = this
				uni.showModal({
					title: that.$t('modalTitle.wxts'),
					content: that.$t('msg.qrdete'), //确认删除
					confirmColor: 'red',
					cancelText: that.$t('index.qx'),
					confirmText: that.$t('dt.delete'),
					success: function(res) {
						if (res.confirm) {
							let data = {
								chatContentId: chatContentId
							}
							that.$Request.post("/app/chat/removeChatContentById", data).then(res => {
								if (res.code == 0) {
									uni.showToast({
										title: that.$t('toastText.sccg'), //'删除成功',
										icon: 'none'
									})
									that.getTimeOrListItem1()

								}
							});
						}
					}
				});
			},

			getDateDiff(data) {
				// 传进来的data必须是日期格式，不能是时间戳
				//var str = data;
				//将字符串转换成时间格式
				var timePublish = new Date(data);
				var timeNow = new Date();
				var minute = 1000 * 60;
				var hour = minute * 60;
				var day = hour * 24;
				var month = day * 30;
				var result = "2";

				var diffValue = timeNow - timePublish;
				var diffMonth = diffValue / month;
				var diffWeek = diffValue / (7 * day);
				var diffDay = diffValue / day;
				var diffHour = diffValue / hour;
				var diffMinute = diffValue / minute;


				if (diffMonth > 3) {
					result = timePublish.getFullYear() + "-";
					result += timePublish.getMonth() + "-";
					result += timePublish.getDate();
				} else if (diffMonth > 1) { //月
					result = data.substring(0, 10);
				} else if (diffWeek > 1) { //周
					result = data.substring(0, 10);
				} else if (diffDay > 1) { //天
					result = data.substring(0, 10);
				} else if (diffHour > 1) { //小时
					result = parseInt(diffHour) + this.$t('dt.hourfb'); //"小时前发布";
				} else if (diffMinute > 1) { //分钟
					result = parseInt(diffMinute) + this.$t('dt.minutesfb'); //"分钟前发布";
				} else {
					result = this.$t('dt.now'); //"刚刚发布";
				}
				return result;
			},
			connect() {
				let userId = this.$queue.getData('userId');
				let that = this
				// console.log(userId)
				if (that.connected || that.connecting) {
					uni.showModal({
						showCancel: false,
						content: that.$t('msg.cflj'), //正在连接或者已经连接，请勿重复连接
						title: that.$t('modalTitle.wxts'),
						cancelText: that.$t('index.qx'),
						confirmText: that.$t('index.sure'),
					});
					return false
				}
				that.connecting = true
				uni.showLoading({
					title: that.$t('loadingText.ljz') + '...' //连接中
				})
				uni.connectSocket({
					url: that.config("WSHOST1") + userId,
					// url: 'ws://192.168.1.17:8893/sqx_fast/chatSocket/' + userId,
					data() {
						return {
							msg: 'Hello'
						}
					},
					header: {
						'content-type': 'application/json'
					},
					method: 'GET',
					success(res) {
						// 这里是接口调用成功的回调，不是连接成功的回调，请注意
						console.log(res, '===========88==')
					},
					fail(err) {
						// 这里是接口调用失败的回调，不是连接失败的回调，请注意
						console.log(err, '=======999======')
					}
				})
				uni.onSocketOpen((res) => {
					that.connecting = false
					that.connected = true
					uni.hideLoading()

				})
				uni.onSocketError((err) => {
					that.connecting = false
					that.connected = false
					uni.hideLoading()
					uni.showModal({
						showCancel: false,
						title: that.$t('modalTitle.wxts'),
						cancelText: that.$t('index.qx'),
						confirmText: that.$t('index.sure'),
						content: that.$t('msg.wljc'),//网络较差，请稍后再试
					});

				})
				uni.onSocketMessage((res) => {
					let resData = JSON.parse(res.data);
					if (resData && resData.messageType == 10) {
						uni.showModal({
							showCancel: false,
							content: resData.content,
							title: that.$t('modalTitle.wxts'),
							cancelText: that.$t('index.qx'),
							confirmText: that.$t('index.sure'),
						});
					} else {
						that.getTimeOrListItem1();
					}
				})
				uni.onSocketClose((res) => {
					that.connected = false
					that.startRecive = false
					that.msg = false
				})
			},
			close() {
				uni.closeSocket()
			},
			getTimeOrListItem1() {
				let userId = this.$queue.getData('userId')
				this.$Request.getT('/app/chat/selectChatContent?page=' + this.page + '&limit=' + this.size +
					'&chatConversationId=' + this.chatConversationId + '&userId=' + userId).then(
					res => {
						this.ListItem = [];
						if (res.data) {
							var time = '';
							res.data.list.forEach(d => {
								d.createTime = this.getDateDiff(d.createTime);
								if (d.createTime === time) {
									d.createTime = '';
								} else {
									time = d.createTime;
								}
								if (d.messageType == 1) {
									if ('string' == typeof(d.content)) {
										d.content = d.content.replace(/<img/g,
											"<img style='width:24px;height:24px;'");
										d.content = d.content.replace(/<p/g,
											"<p style='display: flex;flex-wrap: wrap;align-items: center'");
									}
								}
								if (d.messageType === 4) {
									let data = d.content.split(',');
									d.content = data;
								}
								if (d.messageType === 3) {
									let data = d.content.split(',');
									d.content = data;
								}
								if (d.messageType === 5) {
									var jsonData = JSON.parse(d.content);
									d.content = jsonData;
								}
								if (d.messageType === 7) {
									var jsonData = JSON.parse(d.content);
									d.content = jsonData;
								}
								if (d.messageType === 6 || d.messageType == 5) { //  5视频通话 6语音通话
									let voiceLength = ''
									if (d.voiceLength) {
										voiceLength = d.voiceLength
									} else {
										voiceLength = 0
									}

									let minute = parseInt(voiceLength / 60).toFixed(0)
									let seconds = 0
									if (minute != 0) {
										seconds = parseFloat(voiceLength) - parseInt(minute * 60).toFixed(0)
									} else {
										seconds = d.voiceLength
									}
									if (minute > 10) {
										d.minute = minute
									} else {
										d.minute = '0' + minute
									}
									if (seconds > 10) {
										d.seconds = seconds
									} else {
										d.seconds = '0' + seconds
									}

								}

								this.ListItem.push(d);
							});
							this.ListItem.reverse();
							setTimeout(() => {
								uni.pageScrollTo({
									scrollTop: 99999,
									duration: 0
								});
							}, 50);
						}
						uni.hideLoading();
					});
			},
			//审核发送的消息
			async auditContent(content) {

				let data = {
					content
				};
				let result = await this.$Request.post('/app/user/auditContent', data);
				if (result.code === 0) {
					return true; // 审核成功，返回true
				} else if (result.code === 501) {
					this.clear()
					// this.$queue.showToast('请输入聊天内容');
					uni.showToast({
						title:this.$t('msg.plaltnr'),
						icon:'none'
					})
					return false; // 审核失败，返回false
				} else {
					uni.showToast({
						title: result.msg,
						icon: 'none'
					});
					return false; // 审核失败，返回false
				}
			},
			clear() {
				this.editorCtx.clear({
					success: function(res) {
						console.log("clear success")
					}
				})
			},
			checkString(str) {
				// 匹配一个或多个由<p><br></p >组成的单元，每个单元后可能跟任意数量的空格，但不能有其他内容  
				const regex = /^(<p><br><\/p>\s*)+$/;

				// 去除字符串两端的空格后检查是否匹配正则表达式  
				// 并且确保没有<p><br></p >之外的字符（包括<p><br></p >之前的空格）  
				return regex.test(str.trim()) && !/[^\s<p><br><\/p>]/.test(str);
			},
			async setChatSave(type, url) {
				uni.showLoading({
					title: this.$t('loadingText.fsz')+'...'//发送中
				});

				// #ifndef APP
				this.content = this.content.replaceAll('<br>', "")

				if (this.content.indexOf('<img') == -1) {
					if (type === 1 && this.content == '' || this.content == '<p><br></p><p><br></p>') {
						// this.$queue.showToast('请输入聊天内容');
						uni.showToast({
							title:this.$t('msg.plaltnr'),
							icon:'none'
						})
						return;
					}
				}
				// #endif

				// #ifdef APP
				if (type === 1 && this.content == '' || this.content == '<p><br></p><p><br></p>') {
					// this.$queue.showToast('请输入聊天内容');
					uni.showToast({
						title:this.$t('msg.plaltnr'),
						icon:'none'
					})
					return;
				}
				// #endif
				if (!this.isBtn) {
					if (type == 8 || type == 9) {
						if (!this.Wxvalue) {
							uni.showToast({
								title:this.$t('msg.plawsh'),//'请输入微信号',
								icon: 'none'
							})
							return
						}
					}
				}

				if (this.$queue.getChatSearchKeys(this.content)) {
					uni.showToast({
						title: this.$t('dt.placont'),//"输入内容带有非法关键字请重新输入",
						mask: false,
						duration: 1500,
						icon: "none"
					});

					this.$Request.postT('/app/risk/insertRisk?riskType=5&content=' + this.content).then(res => {

					})
					return;
				}


				//调用接口判断发送的内容是否违规
				if (type === 1) {
					let result = await this.auditContent(this.content); // 需要传入实际的内容参数
					if (result === false) {
						return; // 停止执行 sendMessage 方法的剩余部分
					}
				}
				let userId = this.$queue.getData('userId');
				if (type === 4) {
					this.content = url;
				}
				if (type == 5) { //订单
					this.content = url;
				}

				let data = {};
				if (type == 3) {
					data = {
						userId: this.byUserId,
						content: this.content,
						voiceLength: url,
						messageType: type,
						chatConversationId: this.chatConversationId
					}
				} else if (type == 8) {
					data = {
						userId: this.byUserId,
						content: this.Wxvalue,
						voiceLength: url,
						messageType: type,
						chatConversationId: this.chatConversationId,
						wxStatus: 1
					}
				} else if (type == 9) {
					data = {
						userId: this.byUserId,
						content: this.Wxvalue,
						voiceLength: url,
						messageType: type,
						chatConversationId: this.chatConversationId,
						wxStatus: 1
					}
				} else if (type == 7) { //赠送礼物
					data = {
						userId: this.byUserId,
						content: this.giftItem,
						voiceLength: url,
						messageType: type,
						chatConversationId: this.chatConversationId,
						wxStatus: 1
					}
				} else {
					data = {
						userId: this.byUserId,
						content: this.content,
						messageType: type,
						chatConversationId: this.chatConversationId
					}
				}

				data = JSON.stringify(data);
				let that = this;
				uni.sendSocketMessage({
					data: data,
					success(res) {
						let image_url = that.$queue.getData('image_url');
						if (!image_url) {
							image_url = '/static/logo.png';
						}
						let data = {
							chat: {
								userHead: image_url
							},
							content: that.content,
							type: type,
							sendType: 1
						}
						that.ListItem.push(data);

						setTimeout(() => {
							that.getTimeOrListItem1();
						}, 50);
					},
					fail(err) {
						console.log(err);
					}
				})
				that.clear()
				that.content = '';
				that.Wxvalue = ''
				that.showWx = false
				that.isBtn = false
			},
			//发送图片
			chooseImage(sourceType) {
				let that = this
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission
						.WRITE_EXTERNAL_STORAGE)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTipImg = true
						plus.android.requestPermissions([
							'android.permission.WRITE_EXTERNAL_STORAGE'
						], (success) => {
							that.isShowTipImg = false
						}, (err) => {
							that.isShowTipImg = false
						})
						return
					} else {
						that.isShowTipImg = false
					}

				}
				// #endif
				uni.chooseImage({
					count: 1,
					sourceType: ['album'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							uni.showLoading({
								title: that.$t('loadingText.scz')//'上传中'
							});
							uni.uploadFile({ // 上传接口
								url: that.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									if (url.code == 0) {
										that.content = url.data;
										that.setChatSave(2);
									} else {
										uni.showToast({
											title: url.msg,
											icon: 'none'
										})
									}

								}
							});
						}
					}
				})
			},
			config: function(name) {
				var info = null;
				if (name) {
					var name2 = name.split("."); //字符分割
					if (name2.length > 1) {
						info = configdata[name2[0]][name2[1]] || null;
					} else {
						info = configdata[name] || null;
					}
					if (info == null) {
						let web_config = cache.get("web_config");
						if (web_config) {
							if (name2.length > 1) {
								info = web_config[name2[0]][name2[1]] || null;
							} else {
								info = web_config[name] || null;
							}
						}
					}
				}
				return info;
			},
			//查看大图
			viewImg(item) {
				let imgsArray = [];
				imgsArray[0] = item;
				uni.previewImage({
					current: 0,
					urls: imgsArray
				});
			},
		},
	};
</script>

<style lang="scss">
	@import "../msg/css/style.scss";

	page {
		background: #F5F5F5;
		color: #FFFFFF;
	}

	.tips {
		width: 100%;
		padding: 30rpx;
		font-size: 26rpx;
		color: #333333;
		position: fixed;
		top: 60rpx;
		left: 0;
		z-index: 99999 !important;
		background-color: #ffffff;
	}

	::v-deep.ql-container {
		height: 70rpx !important;
		min-height: 70rpx !important;
		line-height: 70rpx !important;
		color: #333333 !important;
	}

	::v-deep.ql-editor img {
		width: 28px !important;
		height: 28px !important;
	}

	::v-deep.ql-editor p {
		color: #333333 !important;
		display: flex !important;
		height: 70rpx !important;
		align-items: center !important;
	}

	.chat-listitem {
		display: flex;
		margin-top: 20rpx;
		padding: 10rpx;
	}

	.chat-listitem-text {
		color: #333333;
		background: #FFFFFF;
		margin-top: 6rpx;
		width: fit-content;
		padding: 15rpx;
		font-size: 30rpx;
		height: max-content;
		word-wrap: break-word;
		word-break: break-all;
		border-radius: 30rpx 30rpx 0rpx 30rpx;
		margin-right: 20rpx;
	}

	.chat-listitem-textleft {
		color: #FFFFFF;
		background: #FE6D70;
		margin-top: 6rpx;
		width: fit-content;
		padding: 15rpx;
		font-size: 30rpx;
		height: max-content;
		word-wrap: break-word;
		word-break: break-all;
		border-radius: 30rpx 30rpx 30rpx 0rpx;
		margin-left: 20rpx;
	}

	.chat-listitem-textlefts {
		color: #212121;
		margin-top: 6rpx;
		width: fit-content;
		padding: 15rpx;
		font-size: 30rpx;
		height: max-content;
		word-wrap: break-word;
		word-break: break-all;
		background: linear-gradient(180deg, #FFF8F8 0%, #FFFFFF 100%);
		border-radius: 24rpx;
		border: 1px solid #FE6D70;
	}

	.chat-listitem-text2 {
		color: #000000;
		background: #FFFFFF;
		margin-top: 6rpx;
		width: fit-content;
		padding: 15rpx;
		font-size: 30rpx;
		height: max-content;
		word-wrap: break-word;
		word-break: break-all;
		border-radius: 10rpx;

	}

	.chat-listitem-image-type4 {
		color: #000000;
		background: #FFFFFF;
		width: fit-content;
		font-size: 30rpx;
		height: max-content;
		word-wrap: break-word;
		word-break: break-all;
		border-top-left-radius: 20rpx;
		border-top-right-radius: 20rpx;
	}

	.chat-listitem-image {
		margin-top: 5rpx;
		width: 68rpx;
		height: 68rpx;
		border-radius: 55rpx;
	}

	.save {
		width: 130rpx;
		text-align: center;
		border-radius: 10rpx;
		height: 70rpx;
		background: #FFFFFF;
		margin: 5rpx 10rpx 0;
		line-height: 70rpx;
	}

	.jujue {
		width: 210rpx;
		height: 71rpx;
		background: #F3F3F3;
		border-radius: 10rpx;
		font-family: PingFang SC;
		font-weight: 500;
		font-size: 26rpx;
		color: #666666;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.tongyi {
		width: 210rpx;
		height: 71rpx;
		background: #FE6D70;
		border-radius: 10rpx;
		font-family: PingFang SC;
		font-weight: 500;
		font-size: 26rpx;
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.copybtn {
		background: #FE6D70;
		color: #FFFFFF;
		border-radius: 10rpx;
		text-align: center;
		padding: 10rpx 0;


	}

	.popupbot {
		background: #FFFFFF;
		border-radius: 24rpx 24rpx 0 0;
		padding: 30rpx;
		text-align: center;

		.tut {
			font-family: PingFang SC;
			font-weight: 800;
			font-size: 30rpx;
			color: #333333;
			padding: 25rpx 0;
		}

		.tutqx {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 30rpx;
			color: #666666;
			margin-top: 30rpx;
		}
	}

	// 弹框样式
	.popupshow {
		width: 100%;
		background: #FFFFFF;
		position: relative;
		width: 596rpx;
		border-radius: 24rpx;
	}

	.popupshow::before {
		border-radius: 24rpx;
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, #F9E0F7 42%, #FFFFFF 96%);
		z-index: 1;
		/* 确保在垂直渐变之上 */
	}

	.popupshow::after {
		border-radius: 24rpx;
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, transparent, #FFFFFF);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.popupbox {
		position: relative;
		z-index: 99;
		padding: 60rpx 30rpx 40rpx;

		.title {
			font-family: PingFang SC;
			font-weight: 800;
			font-size: 38rpx;
			color: #1E1E1E;
			text-align: center;
		}

		.close {
			position: absolute;
			top: 30rpx;
			right: 30rpx;
			z-index: 99;

			image {
				width: 44rpx;
				height: 44rpx;
			}
		}

		.tit {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 32rpx;
			color: #999999;
			width: 400rpx;
			text-align: center;
			margin: 40rpx auto;
		}

		.xiytit {
			margin: 40rpx 40rpx 0;
			text-align: center;
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 26rpx;
			color: #252525;

			text {
				color: #FE6D70;
			}
		}

		.notu {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #999999;
			text-align: center;
			margin-top: 25rpx;
		}

		.tits {
			width: 526rpx;
			font-family: Source Han Sans CN;
			font-weight: 400;
			font-size: 28rpx;
			color: #999999;
			line-height: 36rpx;
			overflow: hidden; //溢出隐藏
			text-overflow: ellipsis; //省略号
			display: -webkit-box; //
			-webkit-box-orient: vertical; //设置弹性盒子的子元素
			-webkit-line-clamp: 4; //设置显示文本的行数
			margin-top: 30rpx;

		}

		.redjb {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 32rpx;
			color: #FE6D70;
			text-align: center;
		}

		.btn {
			width: 494rpx;
			height: 92rpx;
			background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
			border-radius: 46rpx;
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 28rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;
			margin: 20rpx auto 0;
		}
	}

	.inputbox {
		background: #FFFFFF;
		border-radius: 12rpx;
		padding: 20rpx 25rpx;
		margin: 60rpx 20rpx 40rpx;
	}
</style>