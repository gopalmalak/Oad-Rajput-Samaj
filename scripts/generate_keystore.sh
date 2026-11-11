#!/usr/bin/env bash
# ==============================================================================
# Oad Rajput Samaj - Production Keystore Generator
# ==============================================================================
# This script generates an RSA 2048-bit keystore valid for 10,000 days
# for Google Play Store production app bundle signing.
# ==============================================================================

set -e

KEYSTORE_NAME="upload-keystore.jks"
KEY_ALIAS="upload"
VALIDITY_DAYS=10000

echo "--------------------------------------------------------"
echo "Generating Production Android Keystore: ${KEYSTORE_NAME}"
echo "--------------------------------------------------------"

if [ -f "$KEYSTORE_NAME" ]; then
    echo "Warning: ${KEYSTORE_NAME} already exists in current directory."
    read -p "Do you want to overwrite it? (y/N): " CONFIRM
    if [[ "$CONFIRM" != "y" && "$CONFIRM" != "Y" ]]; then
        echo "Aborted."
        exit 0
    fi
    rm -f "$KEYSTORE_NAME"
fi

keytool -genkeypair \
    -v \
    -keystore "$KEYSTORE_NAME" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity $VALIDITY_DAYS \
    -storetype JKS

echo ""
echo "Keystore generated successfully: ${KEYSTORE_NAME}"
echo "Converting keystore to Base64 for GitHub Secrets..."

if [[ "$OSTYPE" == "darwin"* ]]; then
    # macOS
    base64 -i "$KEYSTORE_NAME" -o keystore_base64.txt
else
    # Linux
    base64 -w 0 "$KEYSTORE_NAME" > keystore_base64.txt
fi

echo "Base64 keystore saved to: keystore_base64.txt"
echo "Copy contents of 'keystore_base64.txt' into GitHub Secret 'SIGNING_KEY'."
echo "--------------------------------------------------------"
