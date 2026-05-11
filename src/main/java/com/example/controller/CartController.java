package com.example.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.entity.CartItem;
import com.example.entity.Product;
import com.example.mapper.ProductMapper;
import com.example.service.CartService;

/*
 * カート機能を担当する Controller
 * 
 * 画面からのリクエストを受け取り、
 * CartService を使ってカート操作を行う
 */
@Controller
@RequestMapping("/cart")
public class CartController {

	/*
	 * カート操作用のサービス
	 */
	private final CartService cartService;

	/*
	 * 商品情報をDBから取得する Mapper
	 */
	private final ProductMapper productMapper;

	/*
	 * コンストラクタ
	 * 
	 * Spring が CartService と ProductMapper を
	 * 自動で渡してくれる
	 */
	public CartController(CartService cartService, ProductMapper productMapper) {
		this.cartService = cartService;
		this.productMapper = productMapper;
	}

	/*
	 * カート一覧を表示する
	 * 
	 * URL:
	 * GET /cart
	 */
	@GetMapping
	public String showCart(HttpSession session, Model model) {

		/*
		 * セッションから現在のカートを取得
		 */
		List<CartItem> cart = cartService.getCart(session);

		/*
		 * カート内商品の小計を合計して
		 * 合計金額を計算する
		 */
		int total = cart.stream()
				.mapToInt(CartItem::getSubtotal)
				.sum();

		/*
		 * 画面にカート情報を渡す
		 * 
		 * Thymeleaf 側では ${cart} で使える
		 */
		model.addAttribute("cart", cart);

		/*
		 * 画面に合計金額を渡す
		 * 
		 * Thymeleaf 側では ${total} で使える
		 */
		model.addAttribute("total", total);

		/*
		 * templates/cart/index.html を表示する
		 */
		return "cart/index";
	}

	/*
	 * カートに商品を追加する
	 * 
	 * URL:
	 * POST /cart/add
	 */
	@PostMapping("/add")
	public String addToCart(
			@RequestParam("productId") int productId,
			HttpSession session) {

		/*
		 * 画面から送られてきた productId を使って
		 * DBから商品情報を1件取得する
		 */
		Product product = productMapper.findById(productId);

		/*
		 * 商品が存在する場合だけカートに追加する
		 */
		if (product != null) {

			/*
			 * セッション内のカートに商品を追加
			 */
			cartService.addItem(session, product);
		}

		/*
		 * カート一覧画面へリダイレクト
		 */
		return "redirect:/cart";
	}

	/*
	 * カートから商品を削除する
	 * 
	 * URL:
	 * POST /cart/remove
	 */
	@PostMapping("/remove")
	public String removeFromCart(
			@RequestParam("productId") int productId,
			HttpSession session) {

		/*
		 * 指定された productId の商品を
		 * カートから削除する
		 */
		cartService.removeItem(session, productId);

		/*
		 * カート一覧画面へリダイレクト
		 */
		return "redirect:/cart";
	}
}