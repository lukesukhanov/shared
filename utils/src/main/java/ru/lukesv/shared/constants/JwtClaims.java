package ru.lukesv.shared.constants;

/**
 * Клеймы JWT.
 */
public interface JwtClaims {
    //region Constants

    /**
     * Дата истечения срока жизни JWT.
     */
    String EXP = "exp";

    /**
     * Строка, связывающая процесс OIDC с ID токеном.
     */
    String NONCE = "nonce";

    /**
     * ID сессии, выданной клиенту OIDC провайдером.
     */
    String SID = "sid";

    /**
     * Хозяин токена.
     */
    String SUB = "sub";

    //endregion
}
