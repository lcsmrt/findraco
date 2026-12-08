package com.lcs.daruma.shared.security;

/**
 * Who a Daruma row belongs to: the issuer of the token and its subject, both opaque strings. No user id of findraco
 * crosses the boundary, so swapping the issuer later is a data update, not a rewrite.
 */
public record PlayerRef(String issuer, String subject) {}
