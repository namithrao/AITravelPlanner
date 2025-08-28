import jwt from 'jsonwebtoken';
import jwksClient from 'jwks-rsa';
import { promisify } from 'util';

// Firebase JWKS URL
const FIREBASE_PROJECT_ID = process.env.FIREBASE_PROJECT_ID;
const JWKS_URL = `https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com`;

if (!FIREBASE_PROJECT_ID) {
    console.error('No Firebase project ID configured. Set FIREBASE_PROJECT_ID environment variable.');
}

const client = jwksClient({
    jwksUri: JWKS_URL,
    cache: true
});

const verifyJwt = promisify(jwt.verify);
function getKey(header, callback) {
    // console.log(`>getKey`);
    client.getSigningKey(header.kid, (err, key) => {
        if (err) return callback(err);
        const signingKey = key.getPublicKey();
        callback(null, signingKey);
    });
}

export const handler = async (event) => {
    const authHeader = event.authorizationToken;
    try {
        const jwtString = authHeader.split(' ')[1];
        const claims = await verifyJwt(jwtString, getKey, { 
            algorithms: ['RS256'],
            audience: FIREBASE_PROJECT_ID,
            issuer: `https://securetoken.google.com/${FIREBASE_PROJECT_ID}`
        });
        
        // Firebase tokens use 'uid' for user ID and may have 'email' and 'name'
        const userId = claims.uid;
        const username = claims.name || claims.email || claims.uid;
                         
        if (!userId) {
            console.error('No user ID found in Firebase token claims');
            return generatePolicy('Deny', event.methodArn);
        }
        
        const principalId = `${userId}|${username}`;
        return generatePolicy('Allow', event.methodArn, principalId);
    } catch (e) {
        console.error(`Failed to parse authorization header: ${e}`);
        return generatePolicy('Deny', event.methodArn);
    }
};

const generatePolicy = (effect, resource, principalId) => {
    console.log(`generatePolicy effect=${effect} pricipalId=${principalId}`);
    return {
        principalId,
        policyDocument: {
            Version: '2012-10-17',
            Statement: [{
                Action: 'execute-api:Invoke',
                Effect: effect,
                Resource: resource
            }]
        }
    };
};