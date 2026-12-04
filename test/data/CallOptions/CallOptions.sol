// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

// Values written in call options, as in x.call{value: v}(""). An expression written only
// inside the braces used to be skipped: it was never evaluated and got no direction
// (found in the NFT sale Pochi, which refunds msg.value - n * price this way).
contract CallOptions {
    // the refund is written only inside the option
    function refundInOption(uint256 n, uint256 price) external payable returns (bool) {
        uint256 p = price / 3;
        (bool ok, ) = msg.sender.call{value: msg.value - n * p}("");
        return ok;
    }

    // control: the same refund through a local variable
    function refundViaLocal(uint256 n, uint256 price) external payable returns (bool) {
        uint256 p = price / 3;
        uint256 refund = msg.value - n * p;
        (bool ok, ) = msg.sender.call{value: refund}("");
        return ok;
    }

    // two options, each with its own expression
    function twoOptions(address to, uint256 amount, uint256 gasLimit) external returns (bool) {
        (bool ok, ) = to.call{value: amount / 4, gas: gasLimit - gasLimit / 64}("");
        return ok;
    }

    function third(uint256 x) external pure returns (uint256) {
        return x / 3;
    }

    // a call with options still returns the callee's result ...
    function resultWithOption(uint256 x, uint256 gasLimit) external view returns (uint256) {
        return this.third{gas: gasLimit / 2}(x);
    }

    // ... as the same call without options does
    function resultWithoutOption(uint256 x) external view returns (uint256) {
        return this.third(x);
    }
}
