<template>
	<div class="nf-list-page">
		<div class="nf-page-hero">
			<span class="nf-page-hero__badge">团购管理</span>
			<h2 class="nf-page-hero__title">团购评价</h2>
			<p class="nf-page-hero__desc">管理团购商品评价，支持按商品标题、用户昵称、手机号与关键字筛选，可查看评论详情、回复与删除违规评价</p>
		</div>

		<div class="nf-filter-card">
			<div class="nf-filter-card__head">
				<i class="el-icon-search"></i>
				<span>筛选条件</span>
			</div>
			<el-form :inline="true" class="nf-filter-form" @submit.native.prevent="select">
				<el-form-item label="商品标题">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入商品标题"
						v-model="title"></el-input>
				</el-form-item>
				<el-form-item label="用户昵称">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
						v-model="userName"></el-input>
				</el-form-item>
				<el-form-item label="手机号">
					<el-input class="nf-filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
						v-model="phone"></el-input>
				</el-form-item>
				<el-form-item label="评论内容/关键字">
					<el-input class="nf-filter-input nf-filter-input--wide" @keydown.enter.native="select" clearable
						placeholder="请输入评论内容/关键字" v-model="content"></el-input>
				</el-form-item>
				<el-form-item label="评价状态">
					<el-select v-model="scoreType" class="nf-filter-select" placeholder="请选择评价状态" @change="select()">
						<el-option v-for="item in scoreTypes" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item class="nf-filter-actions">
					<el-button size="mini" type="primary" icon="el-icon-search" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh-left" @click="cleans">重置</el-button>
					<el-button size="mini" type="primary" icon="el-icon-refresh" @click="refresh">刷新</el-button>
				</el-form-item>
			</el-form>
		</div>

		<div class="nf-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content">
				<el-table-column prop="commentId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="shopName" label="店铺名称" width="200"></el-table-column>
				<el-table-column prop="userName" label="用户昵称">
					<template slot-scope="scope">
						<span class="nf-link-name" v-if="scope.row.userName"
							@click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="userHeader" label="头像">
					<template slot-scope="scope">
						<img v-if="scope.row.userHeader" :src="scope.row.userHeader" alt="" class="nf-avatar-thumb">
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
						<div v-else-if="scope.row.img.split(',')" class="nf-comment-imgs">
							<div v-for="item in scope.row.img.split(',')" class="nf-comment-img-item">
								<el-popover placement="top-start" title="" trigger="hover">
									<img class="nf-comment-img-thumb" :src="item" alt="" slot="reference">
									<img class="nf-comment-img-preview" :src="item" alt="">
								</el-popover>
							</div>
						</div>
						<div v-else>
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-comment-img-thumb" :src="scope.row.img" alt="" slot="reference">
								<img class="nf-comment-img-preview" :src="scope.row.img" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<!-- <el-table-column prop="score" label="评分">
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
      </el-table-column> -->
				<el-table-column prop="reply" label="回复内容" width="180">
					<template slot-scope="scope">
						<span>{{scope.row.reply?scope.row.reply:'未回复'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="180">
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="150">
					<template slot-scope="scope">
						<el-button size="mini" type="danger" :disabled="!isAuth('commentTg:delete')" @click="deletes(scope.row)">删除
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('commentTg:huifu')" @click="replyClick(scope.row)">回复
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-pagination-wrap">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
		</div>
		<!-- 回复 -->
		<el-dialog title="回复" :visible.sync="dialogFormVisible" center>
			<el-form :model="form">
				<el-form-item label="回复内容：" :label-width="formLabelWidth">
					<el-input v-model="form.reply" type="textarea" :rows="4" style="width:65%;" placeholder="请输入回复内容">
					</el-input>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="replyNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
  export default {
    data() {
      return {
        size: 10,
        page: 1,
        goodsId: '',
        form: {
          commentId: '',
          reply: ''
        },
        scoreType: 0,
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
        formLabelWidth: '200px',
        tableDataLoading: false,
        dialogFormVisible: false,
        tableData: [],
        content: '',
        title: '',
        userName: '',
        phone: '',

      }
    },
    methods: {
      // 返回上一级
      prev() {
        this.$router.back()
      },
      handleSizeChange(val) {
        this.size = val;
        this.dataSelect()
      },
      handleCurrentChange(val) {
        this.page = val;
        this.dataSelect()
      },
      // 刷新
      refresh() {
        this.dataSelect()
      },
      //搜索
      select() {
        this.page = 1
        this.dataSelect()
      },
      // 重置
      cleans() {
        this.title = ''
        this.userName = ''
        this.phone = ''
        this.content = ''
        this.page = 1
        this.scoreType = 0
        this.dataSelect()
      },
      // 回复
      replyClick(row) {
        this.dialogFormVisible = true
        this.form.commentId = row.commentId
        if(row.reply){
          this.form.reply = row.reply
        }else{
          this.form.reply = ''
        }
      },
      replyNoticeTo() {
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
                this.dataSelect()
              }
            })
            this.dialogFormVisible = false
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
      deletes(row) {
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
                  this.dataSelect()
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
      // 获取地址数据
      dataSelect() {
        let goodsId = this.$route.query.goodsId
        let page = this.page - 1
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('groupGoodsComment/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': page,
            'size': this.size,
            'userName': this.userName,
            'title': this.title,
            'content': this.content,
            'phone': this.phone,
            'scoreType':this.scoreType,
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data;
          this.tableData = returnData
        })
      },
      // 详情跳转
      updates(row) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: row.userId
          }
        })
      },
      // 商品跳转
      toGoods(title) {
        this.$router.push({
          path: '/shopAdmin1',
          query: {
            title: title
          }
        })
      }
    },
    activated() {
      this.dataSelect()
    }
  };
</script>

<style scoped="scoped">
	.nf-list-page {
		min-width: 0;
	}

	.nf-filter-input {
		width: 150px;
	}

	.nf-filter-input--wide {
		width: 200px;
	}

	.nf-filter-select {
		width: 150px;
	}

	.nf-filter-actions .el-button + .el-button {
		margin-left: 8px !important;
		margin-top: 0 !important;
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

	.nf-avatar-thumb {
		width: 60px;
		height: 60px;
		object-fit: cover;
		border-radius: 6px;
	}

	.nf-comment-imgs {
		display: flex;
		flex-wrap: wrap;
	}

	.nf-comment-img-item {
		margin: 2px;
	}

	.nf-comment-img-thumb {
		width: 50px;
		height: 50px;
		object-fit: cover;
		border-radius: 4px;
	}

	.nf-comment-img-preview {
		width: 200px;
		height: 200px;
		object-fit: cover;
	}
</style>
