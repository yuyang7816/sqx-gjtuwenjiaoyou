<template>
  <div class="nf-list-page">
    <div class="nf-page-hero">
      <span class="nf-page-hero__badge">店铺管理</span>
      <h2 class="nf-page-hero__title">店铺列表</h2>
      <p class="nf-page-hero__desc">管理平台入驻店铺，支持按用户昵称、手机号、店铺名称与城市筛选，可修改、封禁及查看订单、商品与评论</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选条件</span>
      </div>
      <el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
        <el-form-item label="用户昵称">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
            v-model="userNameT"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="phoneT"></el-input>
        </el-form-item>
        <el-form-item label="店铺名称">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入店铺名称"
            v-model="shopNameT"></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入城市"
            v-model="cityT"></el-input>
        </el-form-item>
        <!-- <el-form-item label="状态">
          <el-select v-model="status" class="nf-filter-select" placeholder="请选择" @change="select">
            <el-option v-for="item in statusList" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item class="nf-filter-actions">
          <el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-tabs-bar">
      <el-tab-pane label="店铺列表" name="first">
        <div class="nf-table-card">
        <el-table v-loading="tableDataLoading" :data="tableData.records">

          <el-table-column prop="shopId" label="编号" fixed width="80"></el-table-column>
          <!-- <el-table-column fixed="left" prop="status" label="是否推荐">
						<template slot-scope="scope">
							<el-switch v-model="scope.row.isRecommend" @change="changeTj(scope.row.isRecommend,scope.row)"
								:active-value="openValue" :inactive-value="closeValue" active-color="#13ce66"
								inactive-color="#ff4949">
							</el-switch>
						</template>
					</el-table-column> -->
          <el-table-column label="用户昵称" prop="realName">
            <template slot-scope="scope">
              <span class="nf-link-name" @click="updates(scope.row.userId)">{{
									scope.row.userName ? scope.row.userName : '未绑定'
								}}</span>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号"></el-table-column>
          <el-table-column prop="shopName" label="店铺名称" width="200"></el-table-column>
          <el-table-column prop="shopLabel" label="店铺标签" width="100"></el-table-column>
          <el-table-column prop="businessData" label="营业时间" width="100"></el-table-column>
          <el-table-column prop="statTime" label="开始营业时间" width="120"></el-table-column>
          <el-table-column prop="entTime" label="结束营业时间" width="120"></el-table-column>
          <el-table-column prop="introduce" label="店铺介绍" width="200"></el-table-column>
          <el-table-column prop="shopTitleImg" label="店铺主图" width="150">
            <template slot-scope="scope">
              <div class="nf-thumb-list">
                <div class="nf-thumb-item">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img class="nf-goods-thumb" :src="scope.row.shopTitleImg" alt="" slot="reference">
                    <img class="nf-goods-preview" :src="scope.row.shopTitleImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="shopImg" label="店铺详情图" width="200">
            <template slot-scope="scope">
              <div class="nf-thumb-list">
                <div class="nf-thumb-item" v-for="(item,index) in scope.row.shopImg.split(',')" :key="index">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img class="nf-goods-thumb" :src="item" alt="" slot="reference">
                    <img class="nf-goods-preview" :src="item" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="province" label="省" width="100"></el-table-column>
          <el-table-column prop="city" label="市" width="100"></el-table-column>
          <el-table-column prop="district" label="区" width="100"></el-table-column>
          <el-table-column prop="shopAddress" label="店铺地址" width="200"></el-table-column>
          <el-table-column prop="rate" label="商家佣金比例" width="200">
            <template slot-scope="scope">
              <div>{{scope.row.rate?scope.row.rate:0}}</div>
              <span class="nf-link-name nf-link-name--inline" :class="{'nf-link-name--disabled': !isAuth('shopManage:update')}"
                @click="updateBtn(scope.row)">修改
              </span>
            </template>
          </el-table-column>
          <!-- <el-table-column prop="shopAddress" label="认证信息" width="200">
						<template slot-scope="scope">
							<div>法人姓名：{{scope.row.realName}}</div>
							<div>法人身份证：{{scope.row.identityCardNumber}}</div>
						</template>
					</el-table-column> -->
          <!-- <el-table-column prop="businessLicense" label="营业执照" width="150">
						<template slot-scope="scope">
							<div style="display:flex;flex-wrap: wrap;">
								<div style="margin: 2px;">
									<el-popover placement="top-start" title="" trigger="hover">
										<img style="width: 50px; height: 50px" :src="scope.row.businessLicense" alt=""
											slot="reference">
										<img style="width: 300px; height: 300px" :src="scope.row.businessLicense"
											alt="">
									</el-popover>
								</div>
							</div>
						</template>
					</el-table-column> -->
          <!-- <el-table-column prop="remark" label="审核理由" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.remark?scope.row.remark:'暂无'}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="banRemark" label="封禁原因" width="150">
						<template slot-scope="scope">
							<span>{{scope.row.banRemark?scope.row.banRemark:'暂无'}}</span>
						</template>
					</el-table-column> -->
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>

          <!-- <el-table-column fixed="right" prop="status" label="是否上架">
						<template slot-scope="scope">
							<el-switch v-model="scope.row.isEnable" @change="change2(scope.row.isEnable,scope.row)"
								:active-value="openValue" :inactive-value="closeValue" active-color="#13ce66"
								inactive-color="#ff4949">
							</el-switch>
						</template>
					</el-table-column> -->
          <el-table-column fixed="right" prop="status" label="状态">
            <template slot-scope="scope">
              <span class="nf-status nf-status--normal" v-if="scope.row.status==0">待支付</span>
              <span class="nf-status nf-status--normal" v-if="scope.row.status==1">正常</span>
              <span class="nf-status nf-status--ban" v-if="scope.row.status==2">已封禁</span>

            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="160">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" class="nf-action-btn" :disabled="!isAuth('shopManage:update')"
                @click="updateShop(scope.row)">修改</el-button>
              <el-button size="mini" type="danger" class="nf-action-btn" v-if="scope.row.status==1" :disabled="!isAuth('shopManage:ban')"
                @click="updateBans(scope.row)">封禁</el-button>
              <!-- <el-button size="mini" type="primary" v-if="scope.row.status==1"
								:disabled="!isAuth('shopManage:examine')"
								@click="updateExamine(scope.row)" class="nf-action-btn">审核</el-button> -->
              <el-button size="mini" type="danger" plain v-if="scope.row.status==2"
                :disabled="!isAuth('shopManage:ban')" @click="jiejinBtn(scope.row)" plain
                class="nf-action-btn">解禁</el-button>
              <el-button size="mini" type="primary" class="nf-action-btn" @click="orderListBtn(scope.row)">订单</el-button>
              <el-button size="mini" type="primary" class="nf-action-btn" @click="goodListBtn(scope.row)">商品</el-button>
              <el-button size="mini" type="primary" class="nf-action-btn" @click="pinglunListBtn(scope.row)">评论</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="nf-pagination-wrap">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.total">
          </el-pagination>
        </div>
        </div>
      </el-tab-pane>

    </el-tabs>
    <el-dialog @close="closeUpdate()" title="修改店铺" :visible.sync="dialogVisible" width="50%">
      <el-form label-width="auto" ref="form" :model="shopInfo">
        <el-form-item label="店铺名称">
          <el-input v-model="shopInfo.shopName" placeholder="请输入店铺名称"></el-input>
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="shopInfo.businessData" placeholder="请输入营业时间"></el-input>
        </el-form-item>
        <el-form-item label="每天开始营业时间">
          <el-time-picker value-format="hh:mm:ss" :editable="false" placeholder="请选择每天开始营业时间"
            v-model="shopInfo.statTime" style="width: 100%;"></el-time-picker>
        </el-form-item>
        <el-form-item label="每天结束营业时间">
          <el-time-picker value-format="hh:mm:ss" :editable="false" placeholder="请选择每天结束营业时间" v-model="shopInfo.entTime"
            style="width: 100%;"></el-time-picker>
        </el-form-item>
        <el-form-item label="店铺标签">
          <el-tag :key="index" v-for="(item,index) in shopInfo.shopLabel" closable :disable-transitions="false"
            @close="handleClose(index)">
            {{item}}
          </el-tag>
          <el-input class="input-new-tag" v-if="inputVisible" v-model="inputValue" ref="saveTagInput" size="small"
            @keyup.enter.native="handleInputConfirm" @blur="handleInputConfirm">
          </el-input>
          <el-button v-else class="button-new-tag" size="small" @click="showInput">+ 添 加</el-button>
        </el-form-item>
        <el-form-item label="店铺介绍">
          <el-input type="textarea" :rows="3" placeholder="请输入店铺介绍" v-model="shopInfo.introduce">
          </el-input>
        </el-form-item>
        <el-form-item label="店铺主图">
          <el-upload class="avatar-uploader" :action="this.$http.adornUrlUp('alioss/upload')" :show-file-list="false"
            :on-success="handleAvatarSuccess">
            <img v-if="shopInfo.shopTitleImg" :src="shopInfo.shopTitleImg" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="店铺详情图">
          <div style="display:flex;flex-wrap: wrap;">
            <div class="imgs" v-for="(item,index) in shopInfo.shopImg" :key="index">
              <img width="100%" style="border-radius: 6px;" class="images" height="100%" :src="item" alt="">
              <span class="dels">
                <i class="el-icon-delete" @click="dels(index)"></i>
              </span>
            </div>
            <div class="imgs" style="width: 50%;">
              <el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card" :show-file-list="false"
                :on-success="handleRemove" :on-progress="onprogress">
                <el-progress v-if="percentage>0 && percentage<100" type="circle" :percentage="percentage">
                </el-progress>
                <i v-else class="el-icon-plus"></i>
              </el-upload>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="店铺地址">
          <el-cascader style="width:100%" size="large" :options="options" ref="cascaderAddr" v-model="cityss"
            :placeholder="citysss" @change="handleChange">
          </el-cascader>
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input @keydown.enter.native="selects" type="text" placeholder="请输入详细地址" v-model="shopInfo.shopAddress">
          </el-input>
        </el-form-item>
        <el-form-item label="经度">
          <el-input :disabled="true" v-model="shopInfo.shopLng" placeholder="请选择经度"></el-input>
        </el-form-item>
        <el-form-item label="纬度">
          <el-input :disabled="true" v-model="shopInfo.shopLat" placeholder="请选择纬度"></el-input>
        </el-form-item>
        <!-- <div class="map" id="maps" style="width: 100%;height: 500px;">

				</div> -->
      </el-form>
      <div slot="footer" class="dialog-footer">
        <div class="map" id="maps" style="width: 100%;height: 500px;">

        </div>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="uploudShop()">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog title="封禁店铺" :visible.sync="dialogVisibleBan" width="30%">
      <el-form ref="form" label-width="80px">
        <el-form-item label="封禁理由">
          <el-input v-model="banRemark" type="textarea" :rows="3" placeholder="请输入封禁理由"></el-input>
        </el-form-item>

      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisibleBan = false">取 消</el-button>
        <el-button type="primary" @click="updateBan()">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="审核店铺" :visible.sync="dialogVisibleExa" width="30%">
      <el-form ref="form" label-width="80px">
        <el-form-item label="审核类型">
          <el-radio v-model="res" :label="2">通过</el-radio>
          <el-radio v-model="res" :label="3">拒绝</el-radio>
        </el-form-item>
        <el-form-item label="审核理由">
          <el-input v-model="remarks" type="textarea" :rows="3" placeholder="请输入审核理由"></el-input>
        </el-form-item>

      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisibleExa = false">取 消</el-button>
        <el-button type="primary" @click="updateExamines()">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="订单列表" :visible.sync="dialogVisibleBanOr" center width="80%">
      <div style="margin:5px;display: inline-block;">
        <span>订单状态：</span>
        <el-select v-model="statusOr" placeholder="请选择订单状态" style="width:150px;" @change="selectOr()">
          <el-option v-for="item in statusmainOr" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>&nbsp;&nbsp;&nbsp;&nbsp;
        <span>订单号：</span>
        <el-input style="width: 150px;" @keydown.enter.native="selectOr" clearable placeholder="请输入订单号"
          v-model="orderNumOr"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
        <span>手机号：</span>
        <el-input style="width: 150px;" @keydown.enter.native="selectOr" clearable placeholder="请输入手机号"
          v-model="mobileOr"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
        <span>商品标题：</span>
        <el-input style="width: 150px;" @keydown.enter.native="selectOr" clearable placeholder="请输入商品标题"
          v-model="titleOr"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
      </div>
      <div style="display: inline-block;">
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="selectOr">查询
        </el-button>
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleansOr">重置
        </el-button>
      </div>
      <el-table v-loading="tableDataLoadingOr" :data="tableDataOr.content">
        <el-table-column fixed prop="img" label="商品图片">
          <template slot-scope="scope">
            <img :src="scope.row.img" alt="" width="60" height="60">
          </template>
        </el-table-column>
        <el-table-column prop="title" label="商品标题" width="200">
        </el-table-column>
        <el-table-column prop="price" label="商品价格">
          <template slot-scope="scope">
            <span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="number" label="商品个数">
        </el-table-column>
        <el-table-column prop="goods.startUseTime" label="开始使用时间" width="150">
        </el-table-column>
        <el-table-column prop="goods.endUseTime" label="结束使用时间" width="150">
        </el-table-column>
        <el-table-column prop="goods.createTime" label="商品生效时间" width="150">
        </el-table-column>
        <el-table-column prop="goods.endTime" label="商品结束时间" width="150">
        </el-table-column>
        <el-table-column prop="goods.useRule" label="商品使用规则" width="250">
        </el-table-column>
        <el-table-column prop="descrition" label="订单备注">
          <template slot-scope="scope">
            <span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="订单号" width="200">
          <template slot-scope="scope">
            <span>{{scope.row.orderNum}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="consignee" label="下单人" width="120">
          <template slot-scope="scope">
            <span style="color: #4f9dec;cursor: pointer;" @click="updates(scope.row.userId)">{{scope.row.consignee}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="mobile" label="手机号" width="120">
        </el-table-column>
        <el-table-column prop="payMoney" label="支付金额" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c;cursor:pointer;">{{scope.row.payMoney | numFilter}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="pingMoney" label="平台收益" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c;">{{scope.row.pingMoney ?scope.row.pingMoney:0}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="zhiUserMoney" label="一级代理收益" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c;">{{scope.row.zhiUserMoney ?scope.row.zhiUserMoney:0}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="zhiUserName" label="一级代理昵称" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c;cursor: pointer;" @click="updates(scope.row.zhiUserId)" >{{scope.row.zhiUserName?scope.row.zhiUserName:'-'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="feiMoney" label="二级代理收益" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c;">{{scope.row.feiMoney?scope.row.feiMoney:0}}</span>
          </template>
        </el-table-column>
        <el-table-column prop=" feiUserName" label="二级代理昵称" width="120">
          <template slot-scope="scope">
            <span style="color: #f56c6c;cursor: pointer;" @click="updates(scope.row.feiUserId)" >{{scope.row. feiUserName?scope.row.feiUserName:'-'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payWay" label="支付方式">
          <template slot-scope="scope">
            <span style="color: #4f9dec;" v-if="scope.row.payWay === 1 ">APP微信</span>
            <span style="color: #4f9dec;" v-if="scope.row.payWay === 2 ">公众号微信</span>
            <span style="color: #4f9dec;" v-if="scope.row.payWay === 3 ">小程序微信</span>
            <span style="color: #4f9dec;" v-if="scope.row.payWay === 4 ">app支付宝</span>
            <span style="color: #4f9dec;" v-if="scope.row.payWay === 5 ">H5支付宝</span>
            <span style="color: #4f9dec;" v-if="scope.row.payWay === 6 ">零钱</span>
            <span v-if="scope.row.payWay === null ">未支付</span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" prop="status" label="订单状态">
          <template slot-scope="scope">
            <span style="color: #4f9dec;" v-if="scope.row.status === 1 ">待付款</span>
            <span style="color: #4f9dec;" v-if="scope.row.status === 2 ">待使用</span>
            <span style="color: #999999;" v-if="scope.row.status === 4 ">已使用</span>
            <span style="color: #999999;" v-if="scope.row.status === 5 ">已退款</span>
            <span style="color: #999999;" v-if="scope.row.status === 6 ">已取消</span>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="160">
        </el-table-column>
        <el-table-column prop="finishTime" label="使用时间" width="160">
          <template slot-scope="scope">
            <span>{{scope.row.finishTime?scope.row.finishTime:'未使用'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间" width="160">
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="100">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="orderDetails(scope.row.id)">详情
            </el-button>
            <el-button style="margin: 3px;" v-if="scope.row.status === 2 " size="mini" type="warning"
              @click="rheixaoClick(scope.row)">核销
            </el-button>
            <el-button style="margin-top: 10px;" v-if="scope.row.status === 2 " size="mini" type="primary"
              @click="refundClick(scope.row)">退款
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="color: #B94A48;font-size: 20px;margin-top: 10px;display: inline-block;">本页累计交易统计：{{totalMoney.toFixed(2)}}元</div>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChangeOr" @current-change="handleCurrentChangeOr"
          :page-sizes="[5, 10, 15, 20]" :page-size="limit1" :current-page="page1"
          layout="total,sizes, prev, pager, next" :total="tableDataOr.totalElements">
        </el-pagination>
      </div>
    </el-dialog>
    <el-dialog title="商品列表" :visible.sync="dialogVisibleBanSp" width="80%" center>
      <div style="margin:5px;display: inline-block;">
        <span>商品标题：</span>
        <el-input style="width: 150px;" @keydown.enter.native="selectSp" clearable placeholder="请输入商品标题"
          v-model="titleSp"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
        <span>商品状态：</span>
        <el-select v-model="statusSp" placeholder="请选择商品状态" style="width:150px;" @change="selectSp()">
          <el-option v-for="item in statusmainSp" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>&nbsp;&nbsp;&nbsp;&nbsp;
      </div>
      <div style="display: inline-block;">
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="selectSp">查询
        </el-button>
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleansSp">重置
        </el-button>
        <!-- <el-button style='margin-left:15px;' :disabled="!isAuth('shopAdminTg:add')" size="mini" type="primary"
          icon="document" @click="addShop">发布商品</el-button> -->
      </div>
      <el-table v-loading="tableDataLoadingSp" :data="tableDataSp.content">
        <el-table-column fixed prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column fixed prop="coverImg" label="商品图片">
          <template slot-scope="scope">
            <img :src="scope.row.coverImg" alt="" width="60" height="60">
          </template>
        </el-table-column>
        <el-table-column prop="title" label="商品标题" width="200">
        </el-table-column>
        <!-- <el-table-column prop="inventory" label="库存" width="150">
          <template slot-scope="scope">
            <span>{{scope.row.inventory?scope.row.inventory:'0'}}</span>
            <el-button size="mini" :disabled="!isAuth('shopAdminTg:update')"
              style="color: #4f9dec;background: #fff;border: none;" @click="xiugai(scope.row)">修改</el-button>
            </span>
          </template>
        </el-table-column> -->
        <el-table-column prop="price" label="商品价格">
          <template slot-scope="scope">
            <span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
          </template>
        </el-table-column>

        <el-table-column prop="img" label="轮播图" width="210">
          <template slot-scope="scope">
            <div v-if="scope.row.img">
              <div v-for="(item,index) in scope.row.img.split(',')" style="display: inline-block;width: 60px;">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
                  <img style="width: 300px; height: auto" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else>暂无图片</div>
          </template>
        </el-table-column>
        <el-table-column prop="warmPrompt" label="详情图" width="210">
          <template slot-scope="scope">
            <div v-if="scope.row.warmPrompt">
              <div v-for="(item,index) in scope.row.warmPrompt.split(',')" style="display: inline-block;width: 60px;">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img style="width: 50px; height: 50px;margin-bottom: 10px;" :src="item" alt="" slot="reference">
                  <img style="width: 300px; height: auto" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else>暂无图片</div>
          </template>
        </el-table-column>
        <el-table-column prop="descrition" label="团购套餐详情" width="350">
          <template slot-scope="scope">
            <div v-if="scope.row.reserve.length>0">
              <div v-for="(item,index) in scope.row.reserve" :key="index">
                · {{item.name}}&nbsp;&nbsp;({{item.num}}份)&nbsp;¥{{item.price}}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="商品销量">
        </el-table-column>
        <el-table-column prop="endTime" label="有效时间">
        </el-table-column>
        <el-table-column prop="startUseTime" label="使用时间">
        </el-table-column>
        <el-table-column prop="descrition" label="团购描述" width="200">
        </el-table-column>
        <el-table-column prop="buyReason" label="购买须知" width="200">
        </el-table-column>
        <el-table-column prop="useRule" label="使用规则" width="200">
        </el-table-column>

        <el-table-column prop="createAt" label="创建时间" width="160">
        </el-table-column>
        <el-table-column prop="isRecommend" label="推荐" fixed="right">
          <template slot-scope="scope">
            <span style="color: #13ce66;cursor: pointer;" v-if="scope.row.isRecommend === 1 ">是</span>
        		<span style="color: #ff4949;cursor: pointer;" v-else>否</span>
            <!-- <el-switch v-model="scope.row.isRecommend" @change="changeTj(scope.row.id,scope.row.isRecommend)"
              :active-value="openValue1" :inactive-value="closeValue1" active-color="#13ce66" inactive-color="#ff4949">
            </el-switch> -->
          </template>
        </el-table-column>
        <el-table-column prop="status" label="商品状态" fixed="right">
          <template slot-scope="scope">
            <span style="color: #13ce66;cursor: pointer;" v-if="scope.row.status === 1 ">上架</span>
        		<span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.status === 2 ">下架</span>
            <span style="color: #ff4949;cursor: pointer;" v-if="scope.row.status === 3 ">待审核</span>
            <span style="color: orange;cursor: pointer;" v-if="scope.row.status === 4 ">已驳回</span>
            <!-- <el-switch v-if="scope.row.status === 1||scope.row.status === 2 " v-model="scope.row.status" @change="change(scope.row.id,scope.row.status)"
              :active-value="openValue" :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
            </el-switch> -->
          </template>
        </el-table-column>
        <!-- <el-table-column fixed="right" label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" :disabled="!isAuth('shopAdminTg:update')"
              @click="shopUpdates(scope.$index, scope.row)">修改
            </el-button>
            <el-button size="mini" type="danger" :disabled="!isAuth('shopAdminTg:delete')"
              @click="shopdeletes(scope.row)">删除
            </el-button>
          </template>
        </el-table-column> -->
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChangeSp" @current-change="handleCurrentChangeSp"
          :page-sizes="[5, 10, 15, 20]" :page-size="limit1" :current-page="page1"
          layout="total,sizes, prev, pager, next" :total="tableDataSp.totalElements">
        </el-pagination>
      </div>
    </el-dialog>
    <el-dialog title="评论列表" :visible.sync="dialogVisibleBanPl" width="80%" center>
      <div style="margin:6px 0;display: inline-block;">
        <span>用户昵称：</span>
        <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
          v-model="userNamePl"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
      </div>
      <div style="margin:6px 0;display: inline-block;">
        <span>手机号：</span>
        <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入手机号"
          v-model="phonePl"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
      </div>
      <div style="margin:6px 0;display: inline-block;">
        <span>评论内容/关键字：</span>
        <el-input style="width: 200px;" @keydown.enter.native="select" clearable placeholder="请输入评论内容/关键字"
          v-model="contentPl"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
      </div>
      <div>
        <span>评价状态：</span>
        <el-select v-model="scoreTypePl" placeholder="请选择评价状态" style="width:150px;" @change="refreshPl()">
          <el-option v-for="item in scoreTypes" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </div>
      <div style="margin:6px 0;display: inline-block;">
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="selectPl">查询</el-button>
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleansPl">重置</el-button>
        <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="refreshPl">刷新
        </el-button>
      </div>
      <el-table v-loading="tableDataLoadingPl" :data="tableDataPl.content">
        <el-table-column prop="commentId" label="编号" width="80">
        </el-table-column>
        <!-- <el-table-column prop="shopName" label="店铺名称" width="200"></el-table-column> -->
        <el-table-column prop="userName" label="用户昵称">
          <template slot-scope="scope">
            <span style="color: #4f9dec;cursor: pointer;" v-if="scope.row.userName"
              @click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : '未绑定'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userHeader" label="头像">
          <template slot-scope="scope">
            <img v-if="scope.row.userHeader" :src="scope.row.userHeader" alt="" width="60" height="60">
          </template>
        </el-table-column>
        <!-- <el-table-column prop="sku" label="商品标题" width="180">
          <template slot-scope="scope">
            <span style="color: #B94A48;cursor: pointer;"
              @click="toGoods(scope.row.goods.title)">{{scope.row.goods.title}}</span>
          </template>
        </el-table-column> -->
        <el-table-column prop="content" label="评论内容" width="180">
        </el-table-column>
        <el-table-column label="评论图片" width="150">
          <template slot-scope="scope">
            <div v-if="scope.row.img == null || scope.row.img == ''">
              暂无图片
            </div>
            <div v-else-if="scope.row.img.split(',')" style="display:flex;flex-wrap: wrap;">
              <div v-for="item in scope.row.img.split(',')" style="margin: 2px;">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
                  <img style="width: 200px; height: 200px" :src="item" alt="">
                </el-popover>
              </div>
            </div>
            <div v-else>
              <el-popover placement="top-start" title="" trigger="hover">
                <img style="width: 50px; height: 50px" :src="scope.row.img" alt="" slot="reference">
                <img style="width: 200px; height: 200px" :src="scope.row.img" alt="">
              </el-popover>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评分">
          <template slot-scope="scope">
            <span>{{scope.row.score?scope.row.score:'暂无评分'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评价状态">
          <template slot-scope="scope">
            <span v-if="scope.row.scoreType==1">好评</span>
            <span v-if="scope.row.scoreType==2">中评</span>
            <span v-if="scope.row.scoreType==3">差评</span>
          </template>
        </el-table-column>
        <el-table-column prop="sku" label="商品规格" width="180">
          <template slot-scope="scope">
            <span v-if="scope.row.sku==''">无</span>
            <span v-else>{{scope.row.sku}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reply" label="回复内容" width="180">
          <template slot-scope="scope">
            <span>{{scope.row.reply?scope.row.reply:'未回复'}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" type="danger" :disabled="!isAuth('commentTg:delete')" @click="deletesPl(scope.row)">删除
            </el-button>
            <el-button size="mini" type="primary" :disabled="!isAuth('commentTg:huifu')" @click="replyClickPl(scope.row)">回复
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChangePl" @current-change="handleCurrentChangePl"
          :page-sizes="[10, 20, 30, 50, 100]" :page-size="sizePl" :current-page="pagePl"
          layout="total,sizes, prev, pager, next" :total="tableDataPl.totalElements">
        </el-pagination>
      </div>
    </el-dialog>
    <el-dialog title="修改商家佣金比例" :visible.sync="dialogFormVisibleDz" center>

      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">商家佣金比例：</span>
        <el-input style="width:50%;" v-model="content" type="text" placeholder="请输入商家佣金比例">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleDz = false">取 消</el-button>
        <el-button type="primary" @click="refusetoDz()">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog title="核销" :visible.sync="dialogFormVisible" center>

      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">核销券码：</span>
        <el-input style="width:50%;" v-model="secretKey" type="text"  placeholder="请输入核销券码">
        </el-input>
      </div>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="refuseto()">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 回复 -->
    <el-dialog title="回复" :visible.sync="dialogFormVisibleHf" center>
      <el-form :model="form">
        <el-form-item label="回复内容：" :label-width="formLabelWidth">
          <el-input v-model="form.reply" type="textarea" :rows="4" style="width:65%;" placeholder="请输入回复内容">
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleHf = false">取 消</el-button>
        <el-button type="primary" @click="replyNoticeToPl()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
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
  var map;
  export default {
    data() {
      return {
        formLabelWidth: '200px',
        openValue: 1,
        closeValue: 0,
        cityss: '',
        options: regionData,
        percentage: 0,
        fileList: [],
        remark: '',
        dialogVisible: false,
        userNameT: '',
        phoneT: '',
        shopNameT: '',
        cityT: '',
        phone: '',
        limit: 10,
        page: 1,
        activeName: 'first',
        tableDataLoading: true,
        tableData: [],
        id: '',
        // 1待审核 2审核通过 3审核未通过 4已下架
        statusList: [{
            label: '全部',
            value: ''
          },
          {
            label: '待审核',
            value: 1
          },
          {
            label: '审核通过',
            value: 2
          },
          {
            label: '审核未通过',
            value: 3
          },
          {
            label: '已封禁',
            value: 4
          },
        ],
        status: '', //状态 1待审核 2审核通过 3审核未通过 4已封禁
        shopInfo: {
          shopName: '', //店铺名称
          shopAddress: '', //店铺详细地址
          businessData: '', //营业时间
          statTime: '', //每天开始营业时间
          entTime: '', //每天结束营业时间
          introduce: '', //店铺介绍
          shopLabel: [], //店铺标签
          shopLng: '', //店铺经度坐标
          shopLat: '', //店铺纬度坐标
          province: '', //省
          city: '', //市
          district: '', //区
          shopTitleImg: '', //店铺主图
          shopImg: [], //店铺轮播图

        }, //店铺信息
        inputVisible: false,
        inputValue: '',
        citysss: '',
        dialogVisibleBan: false,
        banRemark: '',
        shopId: '',
        remarks: '', //审核原因
        dialogVisibleExa: false,
        res: 2, //审核类型

        dialogVisibleBanOr: false,
        dialogVisibleBanSp: false,
        dialogVisibleBanPl: false,
        tableDataLoadingOr: false,
        tableDataLoadingSp: false,
        tableDataLoadingPl: false,
        limit1: 10,
        page1: 1,
        tableDataSp: {},
        titleSp: '',
        statusSp: 0,
        statusmainSp: [{
            value: 0,
            label: '全部'
          },
          {
            value: 1,
            label: '上架'
          },
          {
            value: 2,
            label: '下架'
          }
        ],
        tableDataOr: {},
        titleOr: '',
        orderNumOr: '',
        mobileOr: '',
        statusOr: 0,
        statusmainOr: [{
            value: 0,
            label: '全部'
          },
          {
            value: 1,
            label: '待付款'
          },
          {
            value: 2,
            label: '待使用'
          },
          {
            value: 4,
            label: '已使用'
          },
          {
            value: 5,
            label: '已退款'
          },
          {
            value: 6,
            label: '已取消'
          }
        ],
        dialogFormVisibleDz: false,
        content: '',
        dialogFormVisible: false,
        merchantId:'',
        secretKey:'',

        sizePl: 10,
        pagePl: 1,
        scoreTypePl: 0,
        scoreTypes: [{
            value: 0,
            label: '全部'
          },
          {
            value: 1,
            label: '好评'
          },
          {
            value: 2,
            label: '中评'
          },
          {
            value: 3,
            label: '差评'
          }
        ],
        tableDataLoadingPl: false,
        dialogFormVisiblePl: false,
        dialogFormVisibleHf:false,
        tableDataPl: [],
        contentPl: '',
        titlePl: '',
        userNamePl: '',
        phonePl: '',
        form: {
          commentId: '',
          reply: ''
        },
        totalMoney:0,


      }
    },
    filters: {
      numFilter(value) {
        let realVal = ''
        if (!isNaN(value) && value !== '') {
          // 截取当前数据到小数点后两位
          realVal = parseFloat(value).toFixed(2)
        } else {
          realVal = '--'
        }
        return realVal
      }
    },
    methods: {
      // 详情跳转
      updates(userId) {
        if(userId){
          this.$router.push({
            path: '/userDetail',
            query: {
              userId: userId
            }
          })
        }

      },
      //审核
      updateExamines() {
        if (this.res != 2 && !this.remarks) {
          this.$message({
            message: '请输入拒绝理由',
            type: 'warning'
          });
          return
        }
        let that = this
        that.$http({
          url: that.$http.adornUrl('admin/scShop/examine'),
          method: 'get',
          params: that.$http.adornParams({
            'shopId': this.shopId,
            'res': this.res,
            'remarks': this.remarks
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: that.res == 2 ? '审核通过' : '已拒绝',
              type: 'success'
            });
            that.dialogVisibleExa = false
            that.dataSelect()
          } else {
            this.$message.error(data.msg);
          }
        })
      },
      //打开店铺审核弹窗
      updateExamine(row) {
        this.shopId = row.shopId
        this.remarks = ''
        this.res = 2
        this.dialogVisibleExa = true
      },
      //打开封禁店铺弹窗
      updateBans(row) {
        this.shopId = row.shopId
        this.banRemark = ''
        this.dialogVisibleBan = true

      },
      //封禁店铺
      updateBan() {
        if (!this.banRemark) {
          this.$message({
            message: '请输入封禁理由',
            type: 'warning'
          });
          return
        }
        let that = this
        that.$confirm('确定封禁该店铺吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          that.$http({
            url: that.$http.adornUrl('admin/scShop/banShopEnable'),
            method: 'get',
            params: that.$http.adornParams({
              'shopId': that.shopId,
              'banRemark': that.banRemark
            })
          }).then(({
            data
          }) => {
            if (data.code == 0) {
              that.$message({
                message: '操作成功',
                type: 'success'
              });
              that.dialogVisibleBan = false
              that.dataSelect()
            } else {
              that.$message.error(data.msg);
            }
          })
        }).catch(() => {
          that.$message({
            type: 'info',
            message: '已取消'
          });
        });
      },
      //修改店铺
      uploudShop() {
        if (!this.shopInfo.shopName) {
          this.$message({
            message: '请输入店铺名称',
            type: 'warning'
          });
          return
        }
        if (!this.shopInfo.businessData) {
          this.$message({
            message: '请输入营业时间',
            type: 'warning'
          });
          return
        }
        if (!this.shopInfo.statTime) {
          this.$message({
            message: '请选择每天开始营业时间',
            type: 'warning'
          });
          return
        }
        if (!this.shopInfo.entTime) {
          this.$message({
            message: '请选择每天结束营业时间',
            type: 'warning'
          });
          return
        }
        if (this.shopInfo.shopLabel.length == 0) {
          this.$message({
            message: '请输入店铺标签',
            type: 'warning'
          });
          return
        }
        if (!this.shopInfo.introduce) {
          this.$message({
            message: '请输入店铺介绍',
            type: 'warning'
          });
          return
        }
        if (!this.shopInfo.shopTitleImg) {
          this.$message({
            message: '请上传店铺主图',
            type: 'warning'
          });
          return
        }
        if (this.shopInfo.shopImg.length == 0) {
          this.$message({
            message: '请上传店铺轮播图',
            type: 'warning'
          });
          return
        }
        if (!this.shopInfo.shopAddress) {
          this.$message({
            message: '请选择店铺详细地址',
            type: 'warning'
          });
          return
        }
        let datas = JSON.parse(JSON.stringify(this.shopInfo))
        datas.shopLabel = datas.shopLabel.join(',')
        datas.shopImg = datas.shopImg.join(',')
        let that = this
        this.$confirm('确定修改吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          that.$http({
            url: that.$http.adornUrl('admin/scShop/updateGoods'),
            method: 'post',
            data: that.$http.adornData(datas)
          }).then(({
            data
          }) => {
            if (data.code == 0) {
              this.$message({
                message: '修改成功',
                type: 'success'
              });
              that.dialogVisible = false
              that.dataSelect()
            } else {
              this.$message.error(data.msg);
            }
          })
        }).catch(() => {
          this.$message({
            type: 'info',
            message: '已取消'
          });
        });
      },
      selects() {
        let that = this
        // this.address = this.province+ this.city+this.district+this.address
        var addr = that.shopInfo.province + that.shopInfo.city + that.shopInfo.district + that.shopInfo.shopAddress

        jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address=' + addr +
          '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
            myCustomUrlParam: 'veryNice'
          }).then(response => {
          // handle success
          console.log('response', response)
          that.shopInfo.shopLng = response.result.location.lng; // 经度
          that.shopInfo.shopLat = response.result.location.lat; // 纬度
          // that.address = response.result.title
          console.log(that.shopInfo.shopLat, '1111111')
          that.setMap()
        }).catch(error => {
          // handle error
        }).then(() => {
          // always executed
        });
      },
      //初始化地图
      setMap() {
        let that = this
        //设置地图中心点
        var myLatlng = new qq.maps.LatLng(that.shopInfo.shopLat, that.shopInfo.shopLng);
        //定义map变量 调用 qq.maps.Map() 构造函数   获取地图显示容器
        var map = new qq.maps.Map(document.getElementById("maps"), {
          center: myLatlng, // 地图的中心地理坐标。
          zoom: 13, // 地图的中心地理坐标。
          mapTypeId: qq.maps.MapTypeId.ROADMAP //设置地图样式详情参见MapType
        });
        //给定位的位置添加图片标注
        var marker = new qq.maps.Marker({
          position: myLatlng,
          map: map
        });
        //添加监听事件
        qq.maps.event.addListener(map, 'click', function(event) {
          //获取点击的位置经纬度赋值给表单
          that.shopInfo.shopLat = event.latLng.lat
          that.shopInfo.shopLng = event.latLng.lng
          //给地图添加点击的点标注（只能添加一个）
          if (!marker) {
            marker = new qq.maps.Marker({
              position: event.latLng,
              map: map
            });
            return;
          }
          marker.setPosition(event.latLng);

          // 使用经纬度获取详细地址
          jsonp('https://apis.map.qq.com/ws/geocoder/v1/?location=' + event.latLng.getLat() + ',' + event
            .latLng
            .getLng() + '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
              myCustomUrlParam: 'veryNice'
            }).then(response => {
            that.shopInfo.province = response.result.address_component.province //省
            that.shopInfo.city = response.result.address_component.city //市
            that.shopInfo.district = response.result.address_component.district //区
            that.shopInfo.shopAddress = response.result.formatted_addresses.recommend
            that.citysss = that.shopInfo.province + '/' + that.shopInfo.city + '/' + that
              .shopInfo.district
            console.log(that.citysss, '11111111')
          }).catch(error => {
            // handle error
          }).then(() => {
            // always executed
          });

        });
        this.dialogVisible = true

      },
      handleChange(value) {
        value = this.$refs['cascaderAddr'].currentLabels
        this.shopInfo.province = value[0]
        this.shopInfo.city = value[1]
        this.shopInfo.district = value[2]
        if (this.shopInfo.city == '市辖区') {
          this.shopInfo.city = this.shopInfo.province
        }
      },
      // 删除详情图
      dels(index) {
        this.shopInfo.shopImg.splice(index, 1);
      },
      //上传详情图
      handleRemove(file) {
        this.shopInfo.shopImg.push(file.data);
      },
      //上传进度条
      onprogress(event, file, fileList) {
        console.log('详情图上传进度', parseInt(event.percent))
        this.percentage = parseInt(event.percent)
      },
      //上传详情图
      handleAvatarSuccessimgs(e) {
        this.shopInfo.shopImg.push(e.data)
      },
      //上传店铺主图
      handleAvatarSuccess(e) {
        this.shopInfo.shopTitleImg = e.data
      },
      //删除标签
      handleClose(index) {
        this.shopInfo.shopLabel.splice(index, 1);
      },
      //点击添加显示输入框
      showInput() {
        this.inputVisible = true;
        this.$nextTick(_ => {
          this.$refs.saveTagInput.$refs.input.focus();
        });
      },
      //确认标签
      handleInputConfirm() {
        let inputValue = this.inputValue;
        if (inputValue) {
          this.shopInfo.shopLabel.push(inputValue)
        }
        this.inputVisible = false;
        this.inputValue = '';
      },
      //关闭弹窗后还原数据
      closeUpdate() {
        this.shopInfo = {
          shopName: '', //店铺名称
          shopAddress: '', //店铺详细地址
          businessData: '', //营业时间
          statTime: '', //每天开始营业时间
          entTime: '', //每天结束营业时间
          introduce: '', //店铺介绍
          shopLabel: [], //店铺标签
          shopLng: '', //店铺经度坐标
          shopLat: '', //店铺纬度坐标
          province: '', //省
          city: '', //市
          district: '', //区
          shopTitleImg: '', //店铺主图
          shopImg: [], //店铺轮播图
        }
      },
      //储存店铺信息显示修改店铺弹窗
      updateShop(row) {
        this.shopInfo = JSON.parse(JSON.stringify(row))
        if (this.shopInfo.shopLabel) {
          this.shopInfo.shopLabel = this.shopInfo.shopLabel.split(',')
        } else {
          this.shopInfo.shopLabel = []
        }
        if (this.shopInfo.shopImg) {
          this.shopInfo.shopImg = this.shopInfo.shopImg.split(',')
        } else {
          this.shopInfo.shopImg = []
        }
        this.citysss = this.shopInfo.province + '/' + this.shopInfo.city + '/' + this.shopInfo.district
        this.setMap()

      },
      //分页
      handleSizeChange(val) {
        this.limit = val
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val
        this.dataSelect()
      },
      //重置
      cleans() {
        this.page = 1
        this.limit = 10
        this.userNameT = ''
        this.phoneT = ''
        this.shopNameT = ''
        this.cityT = ''
        this.status = ''
        this.dataSelect()
      },
      //查询
      select() {
        this.dataSelect()
      },
      //
      handleClick() {

      },
      // 获取店铺数据列表
      dataSelect() {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('admin/scShop/getAdminShopList'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.limit,
            'userName': this.userNameT,
            'phone': this.phoneT,
            'shopName': this.shopNameT,
            'status': this.status,
            'city': this.cityT,

          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.tableData = returnData
        })
      },
      // 是否启用
      change2(val, row) {
        this.$http({ //admin/scShop/showAndDown  新的 看着替换
          url: this.$http.adornUrl('admin/scShop/updateGoods'),
          method: 'post',
          // params: this.$http.adornParams({
          data: this.$http.adornData({
            'shopId': row.shopId,
            'isEnable': row.isEnable,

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
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {
                this.dataSelect()
              }
            })
          }
        })
      },
      // 是否推荐
      changeTj(val, row) {
        this.$http({
          url: this.$http.adornUrl('admin/scShop/recommendShop'),
          method: 'get',
          params: this.$http.adornParams({
            // data: this.$http.adornData({
            'shopId': row.shopId,
            // 'isEnable': row.isEnable,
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
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {
                this.dataSelect()
              }
            })
          }
        })
      },
      // 解禁
      jiejinBtn(row) {
        var that = this
        that.$confirm('确定解禁该店铺吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          that.$http({
            url: that.$http.adornUrl('admin/scShop/banShopEnable'),
            method: 'get',
            params: that.$http.adornParams({
              'shopId': row.shopId,
              'banRemark': '解禁店铺'
            })
          }).then(({
            data
          }) => {
            if (data.code == 0) {
              that.$message({
                message: '操作成功',
                type: 'success'
              });
              that.dataSelect()
            } else {
              that.$message.error(data.msg);
            }
          })
        }).catch(() => {
          that.$message({
            type: 'info',
            message: '已取消'
          });
        });
      },
      dataSelect1() {
        if (this.$route.query.status) {
          this.status = Number(this.$route.query.status)
        } else {
          this.status = ''
        }
        this.dataSelect()
      },
      // 订单按钮
      orderListBtn(row) {
        this.shopId = row.shopId
        this.titleOr = ''
        this.orderNumOr = ''
        this.mobileOr = ''
        this.statusOr = 0
        this.page1 = 1
        this.ordersSelect()
        this.dialogVisibleBanOr = true

      },
      // 商品按钮
      goodListBtn(row) {
        this.shopId = row.shopId
        this.page1 = 1
        this.titleSp = ''
        this.statusSp = 0
        this.goodsSelect()
        this.dialogVisibleBanSp = true
      },

      // 获取商品列表
      goodsSelect() {
        this.tableDataLoadingSp = true
        this.$http({
          url: this.$http.adornUrl('groupGoods/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page1 - 1,
            'size': this.limit1,
            'status': this.statusSp,
            'type': '',
            'title': this.titleSp,
            'merchantId': this.shopId,
          })
        }).then(({
          data
        }) => {
          this.tableDataLoadingSp = false
          if(data.data.content.length>0){
            for(var i in data.data.content){
              if(data.data.content[i].reserve){
                data.data.content[i].reserve = JSON.parse(data.data.content[i].reserve)
              }

              console.log(data.data.content[i].reserve)
            }
          }
          let returnData = data.data
          this.tableDataSp = returnData
        })
      },
      selectSp() {
        this.page1 = 1
        this.goodsSelect()
      },
      cleansSp() {
        this.titleSp = ''
        this.orderNumOr = ''
        this.mobileOr = ''
        this.statusSp = 0
        this.page1 = 1
        this.goodsSelect()
      },
      handleSizeChangeSp(val) {
        this.limit1 = val
        this.goodsSelect()
      },
      handleCurrentChangeSp(val) {
        this.page1 = val
        this.goodsSelect()
      },
      // 获取订单列表
      ordersSelect() {
        this.totalMoney = 0
        this.tableDataLoadingOr = true
        this.$http({
          url: this.$http.adornUrl('groupOrders/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page1 - 1,
            'size': this.limit1,
            'orderNum': this.orderNumOr,
            'title': this.titleOr,
            'mobile': this.mobileOr,
            'status': this.statusOr,
            'merchantId': this.shopId,
          })
        }).then(({
          data
        }) => {
          this.tableDataLoadingOr = false
          for(var i in data.data.content){
            if(data.data.content[i].payMoney){
            	this.totalMoney= this.totalMoney+data.data.content[i].payMoney
            }
          }
          let returnData = data.data
          this.tableDataOr = returnData
        })
      },
      selectOr() {
        this.page1 = 1
        this.ordersSelect()
      },
      cleansOr() {
        this.titleOr = ''
        this.orderNumOr = ''
        this.mobileOr = ''
        this.statusOr = 0
        this.page1 = 1
        this.ordersSelect()
      },
      handleSizeChangeOr(val) {
        this.limit1 = val
        this.ordersSelect()
      },
      handleCurrentChangeOr(val) {
        this.page1 = val
        this.ordersSelect()
      },
      // 修改点赞次数
      updateBtn(row) {
        this.shopId = row.shopId

        this.content == row.rate
        this.dialogFormVisibleDz = true

      },
      refusetoDz() {
        if (this.content === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入点赞次数',
            type: 'warning'
          });
          return
        }
        this.$http({
          url: this.$http.adornUrl('admin/scShop/updateGoods'),
          method: 'post',
          data: this.$http.adornData({
            'shopId': this.shopId,
            'rate': this.content
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.dialogFormVisibleDz = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.content = ''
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
      // 核销弹框
      rheixaoClick(row){
        this.merchantId = row.merchantId
        this.secretKey = ''
        this.dialogFormVisible = true
      },
      // 核销使用
      refuseto(){
        this.$http({
          url: this.$http.adornUrl('groupOrders/confirm'),
          method: 'get',
          params: this.$http.adornParams({
            'merchantId': this.merchantId,
            'secretKey':this.secretKey,
            'merchantStoreId':0,
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.dialogFormVisible = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.ordersSelect()
              }
            })
          }else{
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {
              }
            })
          }
        })
      },
      // 评论按钮
      pinglunListBtn(row) {
        this.shopId = row.shopId
        this.pagePl = 1
        this.dataSelectPl()
        this.dialogVisibleBanPl = true
      },
      // 获取地址数据
      dataSelectPl() {
        let goodsId = this.$route.query.goodsId
        this.tableDataLoadingPl = true
        this.$http({
          url: this.$http.adornUrl('groupGoodsComment/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.pagePl - 1,
            'size': this.sizePl,
            'userName': this.userNamePl,
            'title': this.titlePl,
            'content': this.contentPl,
            'phone': this.phonePl,
            'scoreType':this.scoreTypePl,
            'merchantId':this.shopId
          })
        }).then(({
          data
        }) => {
          this.tableDataLoadingPl = false
          let returnData = data.data;
          this.tableDataPl = returnData
        })
      },
      handleSizeChangePl(val) {
        this.sizePl = val;
        this.dataSelectPl()
      },
      handleCurrentChangePl(val) {
        this.pagePl = val;
        this.dataSelectPl()
      },
      // 刷新
      refreshPl() {
        this.dataSelectPl()
      },
      //搜索
      selectPl() {
        this.pagePl = 1
        this.dataSelectPl()
      },
      // 重置
      cleansPl() {
        this.titlePl = ''
        this.userNamePl = ''
        this.phonePl = ''
        this.contentPl = ''
        this.scoreTypePl = 0
        this.pagePl = 1
        this.dataSelectPl()
      },
      // 回复
      replyClickPl(row) {
        this.dialogFormVisibleHf = true
        this.form.commentId = row.commentId
        if(row.reply){
          this.form.reply = row.reply
        }else{
          this.form.reply = ''
        }

      },
      replyNoticeToPl() {
        this.$http({
          url: this.$http.adornUrl('groupGoodsComment/reply'),
          method: 'get',
          params: this.$http.adornParams({
            'commentId': this.form.commentId,
            'reply': this.form.reply,
          })
        }).then(({
          data
        }) => {
          if(data.status==0){
            this.$message({
              message: '回复成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.dataSelectPl()
              }
            })
            this.dialogFormVisibleHf = false
          }else{
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {
              }
            })
          }

        })
      },
      // 删除评论
      deletesPl(row) {
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`selfGoodsComment/delete?id=${row.commentId}`),
            method: 'get',
            params: this.$http.adornParams({})
          }).then(({
            data
          }) => {
            if (data.status == 0) {
              this.$message({
                message: '删除成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelectPl()
                }
              })
            }else{
            this.$message({
              message: data.msg,
              type: 'warning',
              duration: 1500,
              onClose: () => {
              }
            })
          }
          })
        }).catch(() => {})
      },
    },
    mounted() {
      if (this.$route.query.status) {
        this.status = Number(this.$route.query.status)
      } else {
        this.status = ''
      }
      this.dataSelect()
    },
    watch: {
      '$route': 'dataSelect1'
    }
  }
</script>
<style>
  .el-upload--picture-card {
    width: 178px !important;
    height: 178px !important;
    line-height: 178px !important;
  }

  .el-dialog__body {
    padding: 30px 20px 0 20px !important;
  }
</style>
<style scoped="scoped">
  .nf-list-page {
    min-width: 0;
  }

  .nf-filter-input {
    width: 150px;
  }

  .nf-filter-actions .el-button + .el-button {
    margin-left: 8px !important;
    margin-top: 0 !important;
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

  .nf-link-name {
    color: var(--nf-brand, #ff56b6);
    cursor: pointer;
  }

  .nf-link-name:hover {
    color: var(--nf-brand-deep, #ff23a0);
  }

  .nf-link-name--inline {
    margin: 5px;
    display: inline-block;
  }

  .nf-link-name--disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }

  .nf-thumb-list {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-goods-thumb {
    width: 50px;
    height: 50px;
    border-radius: 4px;
    object-fit: cover;
    cursor: pointer;
  }

  .nf-goods-preview {
    width: 300px;
    height: auto;
    display: block;
  }

  .nf-status {
    font-size: 13px;
  }

  .nf-status--normal {
    color: #67c23a;
  }

  .nf-status--ban {
    color: #f56c6c;
  }

  .nf-action-btn {
    margin: 3px;
  }

  .nf-table-card .el-button + .el-button {
    margin-left: 0 !important;
    margin-top: 5px !important;
  }

  .imgs {
    position: relative;
    border-radius: 6px;
    width: 178px !important;
    height: 178px !important;
    margin-right: 10px;
    display: inline-block;
    margin-bottom: 10px;
    border-radius: 6px;
  }

  .dels {
    position: absolute;
    top: 0;
    left: 0;
    display: none;
  }

  .dels .el-icon-delete {
    line-height: 178px;
    padding-left: 78px;
    font-size: 25px;
    color: #fff;
  }

  .imgs:hover .dels {
    width: 100%;
    height: 100%;
    background: #000;
    display: block;
    opacity: 0.5;
    border-radius: 6px;
  }

  .avatar-uploader .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }

  .avatar-uploader .el-upload:hover {
    border-color: #409EFF;
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    line-height: 178px;
    text-align: center;
  }

  .avatar {
    width: 178px;
    height: 178px;
    display: block;
  }

  .el-tag+.el-tag {
    margin-left: 10px;
  }

  .button-new-tag {
    margin-left: 10px;
    height: 32px;
    line-height: 30px;
    padding-top: 0;
    padding-bottom: 0;
  }

  .input-new-tag {
    width: 90px;
    margin-left: 10px;
    vertical-align: bottom;
  }

  .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }

  .avatar-uploader {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    border-color: #409EFF;
    width: 178px;
    height: 178px;
  }

  .el-upload:hover {
    border-color: #409EFF;
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    line-height: 178px;
    text-align: center;
  }

  .avatar {
    width: 178px;
    height: 178px;
    display: block;
  }
</style>
