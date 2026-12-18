package com.laorencel.uilibrary.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.laorencel.uilibrary.R
import com.laorencel.uilibrary.databinding.FragmentBaseKtRefreshBinding
import com.laorencel.uilibrary.widget.state.State
import com.laorencel.uilibrary.widget.state.bean.StateItem
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener

/**
 * 通用Fragment，适用需要下拉刷新及上拉加载更多功能的界面。
 * 已实现基础布局，包含headerLayout和footerLayout以及refreshLayout、stateLayout,只需实现layoutID()方法返回布局文件
 */
abstract class KtRefreshFragment<VDB : ViewDataBinding, VM : KtViewModel> : KtFragment<VDB, VM>() {
    protected lateinit var baseBinding: FragmentBaseKtRefreshBinding

    //页面头部（添加在appbarLayout內，toolbar下面，stateLayout上面）
    protected var headerBinding: ViewDataBinding? = null

    //页面底部（添加在bottomAppbar內，stateLayout下面，固定在底部）
    protected var footerBinding: ViewDataBinding? = null

    /**
     * 页面头部布局资源layoutID(添加在appbarLayout內，toolbar下面，stateLayout上面)
     */
    protected open fun headerLayoutID(): Int {
        return -1
    }

    /**
     * 页面底部布局资源layoutID(添加在bottomAppbar內，stateLayout下面，固定在底部)
     */
    protected open fun footerLayoutID(): Int {
        return -1
    }

    override fun createView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        if (!this::baseBinding.isInitialized) {
            baseBinding =
                DataBindingUtil.inflate(inflater, R.layout.fragment_base_kt_refresh, container, false)
            baseBinding.rlRoot.fitsSystemWindows = rootFitsSystemWindows()
            if (layoutID() != -1) {
                contentBinding = DataBindingUtil.inflate(layoutInflater, layoutID(), null, false)
                if (null != contentBinding && null != baseBinding) {
                    //这里的LayoutParams要看contentBinding是加载在哪个父组件里面，相应的获取RelativeLayout还是其他类型。
                    val params = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    contentBinding.root.layoutParams = params
                    baseBinding.refreshLayout.addView(contentBinding.root)
                    baseBinding.refreshLayout.post {
                        val height: Int = baseBinding.refreshLayout.height
                        contentBinding.root.minimumHeight = height
                        baseBinding.stateLayout.minimumHeight = height
                    }
                }
            }

            //页面头部（添加在appbarLayout內，toolbar下面，stateLayout上面）
            if (headerLayoutID() != -1) {
                headerBinding =
                    DataBindingUtil.inflate(layoutInflater, headerLayoutID(), null, false)
                if (null != headerBinding && null != baseBinding) {
                    val params = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    headerBinding!!.root.layoutParams = params
                    baseBinding.topLayout.addView(headerBinding!!.root)
                    baseBinding.topLayout.visibility = View.VISIBLE
                }
            } else {
                baseBinding.topLayout.visibility = View.GONE
            }
            //页面底部（添加在bottomAppbar內，stateLayout下面，固定在底部）
            if (footerLayoutID() != -1) {
                footerBinding =
                    DataBindingUtil.inflate(layoutInflater, footerLayoutID(), null, false)
                if (null != footerBinding && null != baseBinding) {
                    val params = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    footerBinding!!.root.layoutParams = params
                    baseBinding.bottomLayout.addView(footerBinding!!.root)
                    baseBinding.bottomLayout.visibility = View.VISIBLE

                }
            } else {
                baseBinding.bottomLayout.visibility = View.GONE
            }
        } else {
            (baseBinding.root.parent as? ViewGroup)?.removeView(baseBinding.root)
        }

        if (this::baseBinding.isInitialized) {
            baseBinding.refreshLayout.setEnableRefresh(refreshEnable())
            baseBinding.refreshLayout.setEnableLoadMore(loadMoreEnable())
            baseBinding.refreshLayout.setOnRefreshLoadMoreListener(object :
                OnRefreshLoadMoreListener {
                override fun onLoadMore(refreshLayout: RefreshLayout) {
                    this@KtRefreshFragment.onLoadMore(baseBinding.refreshLayout)
                }

                override fun onRefresh(refreshLayout: RefreshLayout) {
                    this@KtRefreshFragment.onRefresh(baseBinding.refreshLayout)
                }
            })

            baseBinding.stateLayout.setOnStateClickListener { view, state ->
                onStateClick(
                    view,
                    state
                )
            }
        }

        return baseBinding.root
    }


    override fun autoRefresh() {
        baseBinding.refreshLayout.autoRefresh()
    }

    override fun autoLoadMore() {
        baseBinding.refreshLayout.autoLoadMore()
    }

    override fun finishRefresh() {
        baseBinding.refreshLayout.finishRefresh()
    }

    override fun finishLoadMore() {
        baseBinding.refreshLayout.finishLoadMore()
    }

    override fun finishLoadMoreWithNoMoreData() {
        baseBinding.refreshLayout.finishLoadMoreWithNoMoreData()
    }

    /**
     * 状态页面切换
     *
     * @param state State状态
     * @param item  StateItem配置
     */
    override fun switchState(state: State?, item: StateItem?) {
        super.switchState(state, item)
        if (this::baseBinding.isInitialized) {
            if (state == State.CONTENT) {
                if (isContentBindingInitialized()) {
                    contentBinding.root.visibility = View.VISIBLE
                }
                baseBinding.stateLayout.visibility = View.GONE
            } else {
                if (isContentBindingInitialized()) {
                    contentBinding.root.visibility = View.GONE
                }
                baseBinding.stateLayout.visibility = View.VISIBLE
                baseBinding.stateLayout.switchState(state, item)
            }
        }
    }
}