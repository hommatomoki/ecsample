package com.example.service;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

import com.example.entity.CartItem;
import com.example.entity.Product;

/*
 * Spring の Service クラス
 * 
 * カート機能の処理をまとめるクラス
 */
@Service
public class CartService {

	/*
	 * セッションに保存するときのキー名
	 * 
	 * session の中では
	 * 
	 * key   : "cart"
	 * value : List<CartItem>
	 * 
	 * という形で保存される
	 */
	private static final String CART_KEY = "cart";

	/*
	 * セッションからカートを取得する
	 * 
	 * もしカートが存在しない場合は、
	 * 新しい空のリストを作成する
	 */
	@SuppressWarnings("unchecked")
	public List<CartItem> getCart(HttpSession session) {

		/*
		 * session に保存されている "cart" を取得
		 * 
		 * getAttribute() の戻り値は Object 型なので
		 * List<CartItem> にキャストしている
		 */
		List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_KEY);

		/*
		 * カートがまだ存在しない場合
		 */
		if (cart == null) {

			/*
			 * 空のカートを作成
			 */
			cart = new ArrayList<>();

			/*
			 * session に保存
			 * 
			 * key   : "cart"
			 * value : 空のリスト
			 */
			session.setAttribute(CART_KEY, cart);
		}

		/*
		 * カートを返す
		 */
		return cart;
	}

	/*
	 * カートに商品を追加する
	 * 
	 * 同じ商品が既に存在する場合は
	 * 数量だけ増やす
	 */
	public void addItem(HttpSession session, Product product) {

		/*
		 * 現在のカートを取得
		 */
		List<CartItem> cart = getCart(session);

		/*
		 * カート内の商品を1件ずつ確認
		 */
		for (CartItem item : cart) {

			/*
			 * 追加しようとしている商品IDと
			 * カート内の商品IDが同じか確認
			 */
			if (item.getProductId() == product.getId()) {

				/*
				 * 同じ商品なら数量を+1
				 */
				item.incrementQuantity();

				/*
				 * 処理終了
				 */
				return;
			}
		}

		/*
		 * 同じ商品が存在しなかった場合
		 * 新しくカートへ追加
		 */
		cart.add(
				new CartItem(
						product.getId(),
						product.getName(),
						product.getPrice()));
	}

	/*
	 * カートから商品を削除する
	 */
	public void removeItem(HttpSession session, int productId) {

		/*
		 * カート取得
		 */
		List<CartItem> cart = getCart(session);

		/*
		 * 条件に一致した商品を削除
		 * 
		 * item.getProductId() == productId
		 * 
		 * が true のものを削除する
		 */
		cart.removeIf(
				item -> item.getProductId() == productId);
	}

	/*
	 * カートを空にする
	 */
	public void clearCart(HttpSession session) {

		/*
		 * session から "cart" を削除
		 */
		session.removeAttribute(CART_KEY);
	}
}