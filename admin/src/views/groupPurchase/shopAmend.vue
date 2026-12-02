<template>
  <div class="nf-form-page">
    <div class="nf-page-hero">
      <a href="#" class="nf-back-link" @click.prevent="prev">
        <icon-svg name="jiantou" class="nf-back-link__icon"></icon-svg>
        返回
      </a>
      <span class="nf-page-hero__badge">团购商品</span>
      <h2 class="nf-page-hero__title">商品修改</h2>
      <p class="nf-page-hero__desc">编辑团购商品基本信息、套餐详情、封面与轮播图及详情图，保存后返回商品列表</p>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-edit-outline"></i>
        <span>基本信息</span>
      </div>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">商品标题</span>
            <el-input class="nf-form-input" placeholder="请输入商品标题" v-model="title"></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">商品价格</span>
            <el-input class="nf-form-input" placeholder="请输入商品价格" type="number" :min="0"
              v-model="price"></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">商品销量</span>
            <el-input class="nf-form-input" placeholder="请输入商品销量" type="number" :min="0"
              v-model="sales"></el-input>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">购买须知</span>
            <el-input class="nf-form-input" placeholder="请输入购买须知" v-model="buyReason"></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">有效时间</span>
            <el-input class="nf-form-input" placeholder="请输入有效时间" type="text" v-model="endTime"></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">使用时间</span>
            <el-input class="nf-form-input" placeholder="请输入使用时间" type="text" v-model="startUseTime"></el-input>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="nf-form-row">
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">团购描述</span>
            <el-input class="nf-form-input" placeholder="请输入团购描述" v-model="descrition"></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">选择商户</span>
            <el-input class="nf-form-input" placeholder="请选择商户" v-model="goodsTitle" @focus="addmerch()"></el-input>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="nf-form-field">
            <span class="nf-form-field__label">商品状态</span>
            <el-select v-model="status" class="nf-form-input" placeholder="请选择商品状态">
              <el-option v-for="(item,index) in statusmain2" :key="item.index" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-tickets"></i>
        <span>使用规则与套餐</span>
      </div>
      <div class="nf-form-field nf-form-field--block">
        <span class="nf-form-field__label">使用规则</span>
        <el-input class="nf-form-input nf-form-input--textarea" type="textarea" :rows="5" placeholder="请输入使用规则"
          v-model="useRule"></el-input>
      </div>
      <div class="nf-package-section">
        <div class="nf-package-section__head">
          <span class="nf-form-field__label">团购套餐详情</span>
          <el-button size="mini" type="primary" plain icon="document" @click="addBtn()">添加</el-button>
        </div>
        <div class="nf-package-list">
          <div v-for="(item,index) in reserve" :key="index" class="nf-package-item">
            <span class="nf-package-item__text">· {{item.name}}&nbsp;&nbsp;({{item.num}}份)&nbsp;¥{{item.price}}</span>
            <div class="nf-package-item__actions">
              <el-button type="primary" icon="el-icon-edit" circle size="mini" @click="updateTc(item,index)"></el-button>
              <el-button icon="el-icon-delete" circle size="mini" @click="deleteTc(index)"></el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="nf-filter-card">
      <div class="nf-filter-card__head">
        <i class="el-icon-picture-outline"></i>
        <span>商品图片</span>
      </div>
      <div class="nf-upload-row">
        <span class="nf-form-field__label nf-upload-row__label">商品封面图</span>
        <div class="nf-upload-box nf-upload-box--cover">
          <el-upload class="avatar-uploader" v-model="coverImg" :action="$http.adornUrlUp('alioss/upload')"
            :show-file-list="false" :on-success="handleAvatarSuccess1">
            <img v-if="coverImg" :src="coverImg" class="nf-upload-preview nf-upload-preview--cover" />
            <i v-else class="el-icon-plus nf-upload-placeholder"></i>
          </el-upload>
        </div>
        <span class="nf-upload-hint">* 封面图上传图片大小为：340*340</span>
      </div>
      <div class="nf-upload-row nf-upload-row--carousel">
        <span class="nf-form-field__label nf-upload-row__label">商品轮播图</span>
        <div class="nf-carousel-list">
          <div v-for="(item,index) of imgs" :key="index" class="nf-carousel-item">
            <img :src="item" class="nf-upload-preview nf-upload-preview--carousel" />
            <div @click="clear(index)" class="divhove">
              <i class="el-icon-delete nf-delete-icon"></i>
            </div>
          </div>
          <el-upload :action="$http.adornUrlUp('alioss/upload')" list-type="picture-card"
            :on-success="handleUploadSuccess" :on-remove="handleRemove">
            <i class="el-icon-plus"></i>
          </el-upload>
        </div>
      </div>
      <div class="nf-upload-hint nf-upload-hint--indent">* 轮播图上传图片大小为：750*582</div>
      <div class="nf-upload-row nf-upload-row--carousel">
        <span class="nf-form-field__label nf-upload-row__label">商品详情图</span>
        <div class="nf-carousel-list">
          <div v-for="(item,index) of warmPrompt" :key="index" class="nf-carousel-item">
            <img :src="item" class="nf-upload-preview nf-upload-preview--carousel" />
            <div @click="clear2(index)" class="divhove">
              <i class="el-icon-delete nf-delete-icon"></i>
            </div>
          </div>
          <div class="nf-upload-box nf-upload-box--detail">
            <el-upload class="avatar-uploader" v-model="coverImg" :action="$http.adornUrlUp('alioss/upload')"
              :show-file-list="false" :on-success="handleUploadSuccess2">
              <i class="el-icon-plus nf-upload-placeholder"></i>
            </el-upload>
          </div>
        </div>
      </div>
    </div>

    <div class="nf-form-actions">
      <el-button size="mini" type="primary" icon="document" @click="prev">返回上一页</el-button>
      <el-button size="mini" type="primary" icon="document" @click="artiReleass">保存</el-button>
    </div>

    <el-dialog title="选择商户" :visible.sync="dialogFormVisible" center>
      <div class="nf-dialog-filter">
        <div class="nf-dialog-filter__field">
          <span class="nf-form-field__label">商户名称</span>
          <el-input class="nf-form-input nf-form-input--sm" @keydown.enter.native="select" clearable
            placeholder="请输入商户名称" v-model="storeName"></el-input>
        </div>
        <div class="nf-dialog-filter__actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
      <el-table v-loading="tableDataLoading" :data="shopData.records">
        <el-table-column fixed prop="shopId" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="shopName" label="商户名称" width="120">
        </el-table-column>
        <el-table-column prop="shopImg" label="商家logo" width="180" align="center">
          <template slot-scope="scope">
            <img v-if="scope.row.shopImg" :src="scope.row.shopImg" alt="" width="80" height="80"
              style="border-radius: 50%;">
            <span v-else>暂无</span>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="绑定用户">
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="addShopmain(scope.row)">添加
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-dialog-pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page" layout="total,sizes, prev, pager, next"
          :total="shopData.total">
        </el-pagination>
      </div>
    </el-dialog>

    <el-dialog title="编辑套餐" :visible.sync="dialogFormVisibleTc" center width="80%">
      <div class="nf-form-field nf-form-field--dialog">
        <span class="nf-form-field__label">单品名称</span>
        <el-input class="nf-form-input" placeholder="请输入单品名称" type="text" v-model="nameTc"></el-input>
      </div>
      <div class="nf-form-field nf-form-field--dialog">
        <span class="nf-form-field__label">单品数量</span>
        <el-input class="nf-form-input" placeholder="请输入单品数量" type="text" v-model="numTc"></el-input>
      </div>
      <div class="nf-form-field nf-form-field--dialog">
        <span class="nf-form-field__label">单品价格</span>
        <el-input class="nf-form-input" placeholder="请输入单品价格" type="text" v-model="priceTc"></el-input>
      </div>
      <div class="nf-dialog-actions">
        <el-button size="mini" type="infos" icon="document" @click="dialogFormVisibleTc=false">取 消</el-button>
        <el-button size="mini" type="primary" icon="document" @click="quedingBtn">确 定</el-button>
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
  import quillConfig from '../mission/quill-config.js'

  import {
    provinceAndCityData,
    regionData,
    provinceAndCityDataPlus,
    regionDataPlus,
    CodeToText,
    TextToCode
  } from 'element-china-area-data'
  const tinymceCDN = 'https://cdn.jsdelivr.net/npm/tinymce-all-in-one@4.9.3/tinymce.min.js'

  export default {
    components: {
      quillEditor
    },
    name: 'Tinymce',
    data() {
      return {
        page: 1,
        limit: 5,
        merchantId: '',
        type: '',
        typeId: '',
        title: '',
        merchants: '',
        province: '',
        city: '',
        options: provinceAndCityData,
        isshow: true,
        shopaderss: '',
        originalPrice: '',
        price: '',
        memberPrice: '',
        coverImg: '',
        commissionPrice: '',
        postagePrice: '',
        img: '',
        buyReason: '',
        inventory: 0,
        sales: '',
        status: '',
        startUseTime: '',
        endUseTime: '',
        isWeekend: '',
        isVacation: '',
        typeDatas: [],
        imgs: [],
        value: [],
        potost: '',
        attr: [],
        statusmain2: [{
            value: 1,
            label: '上架'
          },
          {
            value: 2,
            label: '下架'
          }
        ],
        shopData: [],
        isExpress: '',
        isExpressmain: [{
            value: 1,
            label: '普通商品需要发货'
          },
          {
            value: 2,
            label: '虚拟商品无需发货'
          }
        ],
        positage: 0,
        priceshow: false,
        specifdata: [],
        ruleValue: [],
        headerData: [],
        valueData: [],
        releobject: {
          value: '',
          detail: ''
        },
        useRule: '',
        createTime: '',
        endTime: '',
        isReserve: 1,
        validTime: '',
        useTime: '',
        reserve: [],
        isshow: true,
        ruleshow: false,
        inputValues: {
          inputValue0: '',
          inputValue1: '',
          inputValue2: '',
          inputValue3: '',
          inputValue4: '',
          inputValue5: ''
        },
        ruleId: '',
        specif: '',
        propshow: false,
        attrName: '',
        attrValue: [],
        skuImg: '',
        sku: [],
        merchantId: '',
        isSelect: '',
        homeGoods: '',
        isRecommend: '',
        storeName: '',
        goodsTitle: '',
        isShow: false,
        hideUpload: false,
        hasChange: false,
        hasInit: false,
        tableDataLoading: false,
        dialogFormVisible: false,
        tinymceId: 'tinymceId',
        height: 435,
        toolbar: [],
        menubar: 'file edit insert view format table',
        languageTypeList: {
          'en': 'en',
          'zh': 'zh_CN'
        },
        artiCletypes: [],
        // 富文本内容
        warmPrompt: [],
        quillOption: quillConfig,
        curRowIndex: null,
        hideUpload2: false,
        dialogFormVisibleTc: false,
        nameTc: '',
        numTc: '',
        priceTc: '',
        indexType: '',
        descrition: '',
      }
    },

    methods: {
      handleChange(value) {
        value = this.$refs['cascaderAddr'].currentLabels
        this.province = value[0]
        this.city = value[1]
        this.isshow = false
      },
      // 图标上传
      handleAvatarSuccess(file) {
        if (this.curRowIndex == 0) {
          this.skuImg = file.data;
          this.valueData[0].skuImg = this.skuImg
          return
        } else {
          this.skuImg = file.data;
          this.valueData[this.curRowIndex].skuImg = this.skuImg
        }
      },
      // 是否预约
      agreeChange(val) {
        if (val == 2) {
          this.priceshow = true
        } else {
          this.priceshow = false
        }
      },
      handleChange1(value) {
        this.value.forEach(element => {
          this.typeId = element;
        });
      },
      // 删除
      clear(index) {
        this.imgs.splice(index, 1);
      },
      // 删除
      clear2(index) {
        this.warmPrompt.splice(index, 1);
      },
      // handleChange(file, fileList){
      // 	this.hideUpload = fileList.length >= this.limit;
      // },
      handleRemove(file, fileList) {
        this.hideUpload = fileList.length >= this.limit;
      },
      handleAvatarSuccess1(file, fileList) {
        this.coverImg = file.data
      },
      //上传成功
      handleUploadSuccess(file, fileList) {
        this.potost += file.data + ','
      },
      handleUploadSuccess2(file, fileList) {
        this.warmPrompt.push(file.data)
      },
      handleChange2(file, fileList) {
        this.hideUpload2 = fileList.length >= this.limit;
      },
      handleRemove2(file, fileList) {
        this.hideUpload2 = fileList.length >= this.limit;
      },
      init() {

        let id = this.$route.query.id
        this.$http({
          url: this.$http.adornUrl('groupGoods/find'),
          method: 'get',
          params: this.$http.adornParams({
            'id': id
          })
        }).then(({
          data
        }) => {
          let returnData = data.data;
          let imgs = returnData.img.split(',')
          this.title = returnData.title;
          this.id = returnData.id;
          this.imgs = imgs;
          this.buyReason = returnData.buyReason;
          this.inventory = returnData.inventory;
          this.coverImg = returnData.coverImg;
          this.title = returnData.title;
          this.commissionPrice = returnData.commissionPrice,
            this.originalPrice = returnData.originalPrice;
          this.typeId = returnData.typeId;
          this.merchants = returnData.merchants;
          this.price = returnData.price;
          this.sales = returnData.sales;
          this.memberPrice = returnData.memberPrice;
          this.descrition = returnData.descrition;
          if(returnData.warmPrompt){
             this.warmPrompt = returnData.warmPrompt.split(',')
          }else{
            this.warmPrompt = []
          }

          this.status = returnData.status;
          this.createAt = returnData.createAt;
          this.isSelect = returnData.isSelect;
          this.homeGoods = returnData.homeGoods;
          this.isRecommend = returnData.isRecommend;
          this.isExpress = returnData.isExpress;
          this.createAt = returnData.createAt;
          this.merchantId = returnData.merchantId
          if (returnData.scShop) {
            this.goodsTitle = returnData.scShop.shopName
          }

          // this.merchantSelect(this.merchantId)
          this.createTime = returnData.createTime;
          this.endTime = returnData.endTime;
          this.validTime = returnData.validTime;
          this.startUseTime = returnData.startUseTime;
          this.endUseTime = returnData.endUseTime
          this.isReserve = returnData.isReserve;
          if (this.isReserve == 2) {
            this.priceshow = true
          } else {
            this.priceshow = false
          }

          this.province = returnData.province;
          this.city = returnData.city;
          this.shopaderss = this.province + this.city
          this.isWeekend = returnData.isWeekend;
          this.isVacation = returnData.isVacation;
          this.useRule = returnData.useRule;
          // this.reserve = returnData.reserve;
          this.postagePrice = returnData.postagePrice
          if (returnData.reserve) {
            this.reserve = JSON.parse(returnData.reserve)
          }
        })
      },
      // 返回上一级
      prev() {
        this.$router.back()
      },
      // 修改商品
      artiReleass() {
        let id = this.$route.query.id
        if (this.imgs == '') {
          this.img = this.potost
          this.img = this.img.substr(0, this.img.length - 1)
        } else {
          this.img = this.potost + this.imgs
        }
        // let warmPrompts = this.warmPrompt.substr(0, this.warmPrompt.length - 1)
        if (this.title == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品标题',
            type: 'warning'
          });
          return
        }
        if (this.price == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品价格',
            type: 'warning'
          });
          return
        }

        if (this.status == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择商品状态',
            type: 'warning'
          });
          return
        }
        if (this.sales === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品销量',
            type: 'warning'
          });
          return
        }
        if (this.buyReason == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入必买理由',
            type: 'warning'
          });
          return
        }
        if (this.coverImg == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择商品封面图',
            type: 'warning'
          });
          return
        }

        if (this.endTime == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入有效时间',
            type: 'warning'
          });
          return
        }
        if (this.startUseTime == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入使用时间',
            type: 'warning'
          });
          return
        }

        if (this.merchantId == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择商户',
            type: 'warning'
          });
          return
        }
        if (this.useRule == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入使用规则',
            type: 'warning'
          });
          return
        }
        if (this.warmPrompt.length == 0) {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请上传商品详情图',
            type: 'warning'
          });
          return
        }
        this.$http({
          url: this.$http.adornUrl('groupGoods/update'),
          method: 'post',
          data: this.$http.adornData({
            'id': id,
            'img': this.img,
            'title': this.title,
            'typeId': this.typeId,
            'merchants': this.merchants,
            'originalPrice': this.originalPrice,
            'price': this.price,
            'memberPrice': this.memberPrice,
            'sales': this.sales,
            'status': this.status,
            'province': this.province,
            'city': this.city,
            'coverImg': this.coverImg,
            'merchantId': this.merchantId,
            'descrition': this.descrition,
            'warmPrompt': this.warmPrompt.toString(),
            'createTime': this.createTime,
            'endTime': this.endTime,
            'validTime': this.validTime,
            'startUseTime': this.startUseTime,
            'endUseTime': this.endUseTime,
            'useRule': this.useRule,
            'isWeekend': this.isWeekend,
            'isVacation': this.isVacation,
            'isReserve': this.isReserve,
            'reserve': JSON.stringify(this.reserve),
            'commissionPrice': this.commissionPrice,
            'isSelect': this.isSelect,
            'homeGoods': this.homeGoods,
            'buyReason': this.buyReason,
            'inventory': this.inventory,
            'isRecommend': this.isRecommend,
            'isExpress': this.isExpress,
            'postagePrice': this.postagePrice,
            'createAt': this.createAt,
            'attr': this.attr,
            'sku': this.sku
          })
        }).then(({
          data
        }) => {
          if (data.status == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.$router.back()
              }
            })
          }
          if (data.status == -1) {
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
            })
          }

        })
      },

      handleInputConfirm(index, item) {
        let inputValue = this.inputValues[index];
        if (inputValue) {
          var detailarr = item.detail.split(',')
          detailarr.push(inputValue)
          for (var i = 0; i < detailarr.length; i++) {
            for (var j = 0; j < detailarr.length; j++) {
              if (detailarr[i] == detailarr[j] && i != j) {
                detailarr.splice(j, 1);
              }
            }
          }
          item.detail = String(detailarr)
          this.inputValues[index] = '';
        }
        this.inputVisible = false;
      },
      //搜索
      select() {
        this.dataSelect()
      },
      // 重置
      cleans() {
        this.storeName = ''
        this.dataSelect()
      },
      handleSizeChange(val) {
        this.limit = val;
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val;
        this.dataSelect()
      },
      //发布商品弹框
      addmerch() {
        this.dialogFormVisible = true
        this.dataSelect()
      },
      addShopmain(row) {
        this.goodsTitle = row.shopName
        this.merchantId = row.shopId
        this.dialogFormVisible = false
      },
      // 商户列表
      dataSelect() {
        // this.storeName = ''
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('admin/scShop/getAdminShopList'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.limit,
            'userName': '',
            'phone': '',
            'shopName': this.storeName,
            'status': 1,
            'city': '',

          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.shopData = returnData
        })
      },
      // 获取商户详情
      merchantSelect(merchantId) {
        this.$http({
          url: this.$http.adornUrl('merchant/selectById'),
          method: 'get',
          params: this.$http.adornParams({
            'merchantId': merchantId,
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.storeName = returnData.storeName
        })
      },
      // 添加套餐 按钮
      addBtn() {
        this.indexType = ''
        this.nameTc = ''
        this.numTc = ''
        this.priceTc = ''
        this.dialogFormVisibleTc = true
      },
      // 编辑套餐 确定按钮
      quedingBtn() {
        if (this.indexType === '') {
          var datas = {}
          datas.name = this.nameTc
          datas.num = this.numTc
          datas.price = this.priceTc
          this.reserve.push(datas)
        } else {


          var datas = {}
          datas.name = this.nameTc
          datas.num = this.numTc
          datas.price = this.priceTc
          this.reserve.splice(this.indexType, 1, datas);
        }

        this.dialogFormVisibleTc = false
      },
      // 修改套餐按钮
      updateTc(row, index) {
        this.indexType = index

        this.nameTc = row.name
        this.numTc = row.num
        this.priceTc = row.price
        this.dialogFormVisibleTc = true
      },
      // 删除套餐按钮
      deleteTc(index) {
        this.reserve.splice(index, 1);
      }
    },
    mounted() {
      this.init()
      this.dataSelect()
    },
    watch: {
      '$route': 'init'
    }
  }
</script>

<style scoped="scoped">
  .nf-form-page {
    min-width: 0;
    padding-bottom: 16px;
  }

  .nf-back-link {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    margin-bottom: 12px;
    font-size: 14px;
    color: var(--nf-text-secondary, #909399);
    text-decoration: none;
  }

  .nf-back-link:hover {
    color: var(--nf-brand, #ff56b6);
  }

  .nf-back-link__icon {
    width: 1.2em;
    height: 1.2em;
  }

  .nf-form-row + .nf-form-row {
    margin-top: 12px;
  }

  .nf-form-field {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }

  .nf-form-field--block {
    margin-bottom: 16px;
  }

  .nf-form-field--dialog {
    margin-bottom: 12px;
  }

  .nf-form-field__label {
    font-size: 13px;
    color: var(--nf-text-regular, #606266);
    line-height: 1.4;
  }

  .nf-form-input {
    width: 100%;
  }

  .nf-form-input--sm {
    width: 200px;
  }

  .nf-form-input--textarea {
    max-width: 640px;
  }

  .nf-package-section {
    margin-top: 4px;
  }

  .nf-package-section__head {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
  }

  .nf-package-list {
    padding-left: 4px;
  }

  .nf-package-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 8px 12px;
    margin-bottom: 8px;
    background: var(--nf-sidebar-bg-alt, #F7F8FA);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 6px;
  }

  .nf-package-item__text {
    font-size: 13px;
    color: var(--nf-text-primary, #303133);
    min-width: 0;
    flex: 1;
  }

  .nf-package-item__actions {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;
  }

  .nf-upload-row {
    display: flex;
    align-items: flex-start;
    gap: 16px;
    margin-bottom: 16px;
  }

  .nf-upload-row:last-child {
    margin-bottom: 0;
  }

  .nf-upload-row__label {
    flex-shrink: 0;
    width: 90px;
    padding-top: 8px;
  }

  .nf-upload-row--carousel {
    align-items: center;
  }

  .nf-upload-box {
    width: 148px;
    height: 148px;
    background-color: #fbfdff;
    border: 1px dashed var(--nf-border, #c0ccda);
    border-radius: 6px;
    text-align: center;
    line-height: 148px;
    overflow: hidden;
    flex-shrink: 0;
  }

  .nf-upload-box--cover >>> .el-upload,
  .nf-upload-box--detail >>> .el-upload {
    width: 100%;
    height: 100%;
    line-height: 148px;
  }

  .nf-upload-preview--cover {
    width: 140px;
    height: 140px;
    vertical-align: middle;
  }

  .nf-upload-preview--carousel {
    width: 148px;
    height: 148px;
    border-radius: 6px;
    object-fit: cover;
  }

  .nf-upload-placeholder {
    font-size: 28px;
    color: #8c939d;
  }

  .nf-upload-hint {
    font-size: 12px;
    color: #f56c6c;
    padding-top: 8px;
  }

  .nf-upload-hint--indent {
    margin: -8px 0 12px 106px;
  }

  .nf-carousel-list {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;
    min-width: 0;
  }

  .nf-carousel-item {
    position: relative;
  }

  .nf-delete-icon {
    margin: 0;
    font-size: 18px;
    color: #fff;
  }

  .nf-form-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 12px;
    padding: 16px;
    background: var(--nf-card-bg, #fff);
    border: 1px solid var(--nf-border, #E8EAED);
    border-radius: 8px;
    box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, .06));
  }

  .nf-form-actions .el-button + .el-button {
    margin-left: 0 !important;
  }

  .nf-dialog-filter {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-end;
    gap: 12px 16px;
    margin-bottom: 12px;
  }

  .nf-dialog-filter__field {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  .nf-dialog-filter__actions {
    display: flex;
    gap: 8px;
    padding-bottom: 2px;
  }

  .nf-dialog-pagination {
    text-align: center;
    margin-top: 12px;
  }

  .nf-dialog-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 24px;
  }

  .nf-dialog-actions .el-button + .el-button {
    margin-left: 0 !important;
  }

  .divhove {
    position: absolute;
    width: 100%;
    height: 100%;
    left: 0;
    top: 0;
    opacity: 0;
    cursor: default;
    text-align: center;
    padding-top: 50%;
    border-radius: 6px;
    background-color: rgba(0, 0, 0, .5);
    -webkit-transition: opacity .3s;
    transition: opacity .3s;
  }

  .divhove:hover {
    opacity: 0.8;
  }

  .el-table--enable-row-transition .el-table__body td {
    text-align: center;
  }

  .el-table .cell {
    text-align: center !important;
  }
</style>
